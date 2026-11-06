import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 熔断压测脚本（单文件，Java 17，无 Spring 依赖）
 *
 * 用法：
 *   java CircuitBreakerBenchmark.java baseline "http://localhost:8081/base/stats/organ/%d" 500 200 "1,2,3,4,5"
 *   java CircuitBreakerBenchmark.java trigger  "http://localhost:8081/base/stats/organ/%d" 10 1 "1,2,3,4,5"
 *   java CircuitBreakerBenchmark.java open     "http://localhost:8081/base/stats/organ/%d" 500 200 "1,2,3,4,5"
 *   java CircuitBreakerBenchmark.java recover  "http://localhost:8081/base/stats/organ/%d" 1 1 "6,7"
 *
 * 重要：
 * 1. 直连 base-service，不要走网关，否则会先被限流。
 * 2. trigger 前停掉整个 Redis + Sentinel，只停主节点会触发 Sentinel 切换。
 * 3. trigger 时每个请求必须真的访问 Redis：
 *    - 要么临时注释掉 StatsServiceImpl 里的 L1（Caffeine）查询；
 *    - 要么 ids 给足够多、且都是真实存在的机构 ID。
 *    否则第二次请求开始就命中 Caffeine，熔断计数器根本不会增加。
 * 4. recover 用一个新的、L1 里没有的 organId，否则探针可能命中 L1 直接返回成功，
 *    熔断被错误关闭，实际上 Redis 还没恢复。
 */
public class CircuitBreakerBenchmark {
//
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            printUsage();
            return;
        }

        String mode = args[0];
        String urlTemplate = args.length > 1
                ? args[1]
                : "http://localhost:8081/base/stats/organ/%d";
        int defaultRequests = "trigger".equals(mode) ? 10 : 500;
        int requests = args.length > 2 ? Integer.parseInt(args[2]) : defaultRequests;
        int concurrency = args.length > 3 ? Integer.parseInt(args[3]) : 200;
        long[] ids = parseIds(args.length > 4 ? args[4] : "1");

        System.out.printf("mode=%s%nurl=%s%nrequests=%d concurrency=%d ids=%s%n",
                mode, urlTemplate, requests, concurrency, Arrays.toString(ids));

        if ("trigger".equals(mode) && ids.length == 1) {
            System.out.println("警告: 只有一个 organId，如果 L1 开启，第二次请求就会命中 Caffeine，");
            System.out.println("      测不到 Redis 失败。请多给几个真实机构 ID，或临时注释 L1。");
        }

        switch (mode) {
            case "baseline" -> baseline(urlTemplate, requests, concurrency, ids);
            case "trigger" -> trigger(urlTemplate, requests, ids);
            case "open" -> open(urlTemplate, requests, concurrency, ids);
            case "recover" -> recover(urlTemplate, ids);
            default -> printUsage();
        }
    }

    /**
     * Redis 正常时的基线。
     * 注意：如果 L1 已热，这里测到的是 Caffeine 延迟，不是 Redis 延迟。
     */
    private static void baseline(String urlTemplate, int requests, int concurrency, long[] ids)
            throws Exception {
        System.out.println("\n=== baseline: Redis 正常 ===");
        runConcurrent(urlTemplate, Math.min(50, requests), Math.min(concurrency, 20), ids, false);
        List<Sample> samples = runConcurrent(urlTemplate, requests, concurrency, ids, true);
        printReport("baseline", samples);
    }

    /**
     * 顺序请求，观察熔断打开。
     * 阈值是 5：前 5 次失败，第 6 次开始应该快速返回兜底。
     */
    private static void trigger(String urlTemplate, int requests, long[] ids) throws Exception {
        System.out.println("\n=== trigger: Redis 已停，顺序请求，观察熔断打开 ===");
        System.out.println("提示：前 5 次应较慢，之后延迟明显下降");

        List<Sample> samples = new ArrayList<>();
        for (int i = 0; i < requests; i++) {
            long id = ids[i % ids.length];
            Sample s = call(urlTemplate.formatted(id));
            samples.add(s);
            System.out.printf("  #%02d organId=%d latency=%dms status=%s%n",
                    i + 1, id, s.ms(), s.statusText());
            Thread.sleep(200);
        }
        printReport("trigger", samples);
    }

    /**
     * 熔断打开后的并发压测。
     * 此时注解会在方法执行前拦截，不需要冷 key，L1 是否有值都不影响。
     */
    private static void open(String urlTemplate, int requests, int concurrency, long[] ids)
            throws Exception {
        System.out.println("\n=== open: 熔断已打开，压测兜底延迟 ===");
        List<Sample> samples = runConcurrent(urlTemplate, requests, concurrency, ids, true);
        printReport("open", samples);
    }

    /**
     * 恢复验证。
     * 一定要用 L1 里没有的 organId，否则探针命中 L1 会误判 Redis 已恢复。
     */
    private static void recover(String urlTemplate, long[] ids) throws Exception {
        System.out.println("\n=== recover: Redis 已恢复并过了冷却期 ===");
        long probeId = ids[0];
        Sample s1 = call(urlTemplate.formatted(probeId));
        System.out.printf("探针请求 organId=%d latency=%dms status=%s%n",
                probeId, s1.ms(), s1.statusText());

        long confirmId = ids.length > 1 ? ids[1] : probeId;
        Sample s2 = call(urlTemplate.formatted(confirmId));
        System.out.printf("确认请求 organId=%d latency=%dms status=%s%n",
                confirmId, s2.ms(), s2.statusText());
    }

    private static List<Sample> runConcurrent(String urlTemplate, int requests, int concurrency,
                                              long[] ids, boolean print) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(concurrency);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(requests);
        List<Sample> samples = Collections.synchronizedList(new ArrayList<>(requests));

        for (int i = 0; i < requests; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    start.await();
                    long id = ids[idx % ids.length];
                    samples.add(call(urlTemplate.formatted(id)));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        done.await(5, TimeUnit.MINUTES);
        pool.shutdownNow();

        if (print) {
            System.out.printf("完成 %d/%d 个请求%n", samples.size(), requests);
        }
        return samples;
    }

    private static Sample call(String url) {
        long start = System.nanoTime();
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - start) / 1_000_000;
            return new Sample(ms, response.statusCode(), null);
        } catch (Exception e) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            return new Sample(ms, -1, e.getClass().getSimpleName());
        }
    }

    private static void printReport(String name, List<Sample> samples) {
        if (samples.isEmpty()) {
            System.out.println("没有样本");
            return;
        }

        List<Long> costs = new ArrayList<>(samples.size());
        Map<String, Integer> statusCount = new TreeMap<>();

        for (Sample s : samples) {
            costs.add(s.ms());
            String key = s.status() == -1 ? "ERR:" + s.error() : String.valueOf(s.status());
            statusCount.merge(key, 1, Integer::sum);
        }

        Collections.sort(costs);
        long p50 = percentile(costs, 0.50);
        long p95 = percentile(costs, 0.95);
        long p99 = percentile(costs, 0.99);
        long max = costs.get(costs.size() - 1);
        double avg = costs.stream().mapToLong(Long::longValue).average().orElse(0);

        System.out.println("\n--- " + name + " ---");
        System.out.printf("样本=%d 平均=%.1fms P50=%dms P95=%dms P99=%dms max=%dms%n",
                costs.size(), avg, p50, p95, p99, max);
        System.out.println("状态分布: " + statusCount);
    }

    private static long percentile(List<Long> sorted, double p) {
        int idx = (int) Math.ceil(sorted.size() * p) - 1;
        idx = Math.max(0, Math.min(idx, sorted.size() - 1));
        return sorted.get(idx);
    }

    private static long[] parseIds(String raw) {
        String[] parts = raw.split(",");
        long[] ids = new long[parts.length];
        for (int i = 0; i < parts.length; i++) {
            ids[i] = Long.parseLong(parts[i].trim());
        }
        return ids;
    }

    private static void printUsage() {
        System.out.println("""
                用法:
                  java CircuitBreakerBenchmark.java baseline <url> <requests> <concurrency> <ids>
                  java CircuitBreakerBenchmark.java trigger  <url> <requests> <ids>
                  java CircuitBreakerBenchmark.java open     <url> <requests> <concurrency> <ids>
                  java CircuitBreakerBenchmark.java recover  <url> <ids>

                示例:
                  java CircuitBreakerBenchmark.java baseline "http://localhost:8081/base/stats/organ/%d" 500 200 "1,2,3,4,5"
                  java CircuitBreakerBenchmark.java trigger  "http://localhost:8081/base/stats/organ/%d" 10 1 "1,2,3,4,5"
                  java CircuitBreakerBenchmark.java open     "http://localhost:8081/base/stats/organ/%d" 500 200 "1,2,3,4,5"
                  java CircuitBreakerBenchmark.java recover  "http://localhost:8081/base/stats/organ/%d" 1 1 "6,7"

                注意:
                  - 直连 base-service，不要走网关
                  - trigger 前停掉整个 Redis + Sentinel
                  - trigger 时每个请求必须打到 Redis：ids 要足够多且都是真实机构，或临时注释 L1
                  - recover 前重启 Redis，等过 30s 冷却期，并用 L1 里没有的 organId
                """);
    }

    private record Sample(long ms, int status, String error) {
        String statusText() {
            return status == -1 ? "ERR " + error : String.valueOf(status);
        }
    }
}
