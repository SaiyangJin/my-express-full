package com.github.computer114514.dispatch.service.job;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@SpringBootTest
class TruckPlanJobTest
{
    private static final String FREIGHT_A2B_KEYS = "freight_A2B_keys";
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RedisTemplate<String,Object> redisTemplate;

    @Test
    public void testTime(){
        //0，从set找到keys
        long startNanoTime = System.nanoTime();
        //不要忘记freight:*
//        Set<String> keys = stringRedisTemplate.opsForSet().members(FREIGHT_A2B_KEYS);
        Set<String> keys = redisTemplate.keys("freight:*");
        //计算代码耗时
        log.info("全扫取key耗时：{}毫秒", (System.nanoTime() - startNanoTime) / 1000000);
    }
    @Test
    public void testTimeBetter(){
        //0，从set找到keys
        long startNanoTime = System.nanoTime();
        //不要忘记freight:*
        Set<String> keys = stringRedisTemplate.opsForSet().members(FREIGHT_A2B_KEYS);
        //计算代码耗时
        log.info("列表取key耗时：{}毫秒", (System.nanoTime() - startNanoTime) / 1000000);
    }

    @Test
    public void testTimeWorse(){
        for(int i=0;i<5;i++){
            testTime();
        }
        for(int i=0;i<5;i++){
            testTimeBetter();
        }
        System.out.println("==============================================================");
        for(int i=0;i<10;i++){
            testTime();
        }
        for(int i=0;i<10;i++){
            testTimeBetter();
        }

    }
    @Test
    public void testKeysPerformance() {
        // 1. 生成1000个测试键（首次运行后可注释掉）
        System.out.println("开始写入200个路径测试键...");
        for (int i = 0; i < 200; i++) {
            String key = "freight:" + i + ":114514 ";
            redisTemplate.opsForSet().add(FREIGHT_A2B_KEYS,key);
            redisTemplate.opsForList().leftPush(key, "test_data_" + i);
        }

        System.out.println("开始写入30000个非路径测试键...");
        for (int i = 0; i < 30000; i++) {
            String key = "not_freight:" + i + ":1919810 ";
            redisTemplate.opsForValue().set(key, "test_data");
        }
        System.out.println("写入完成！");

        // 2. 统计 KEYS 命令在1000个键下的真实耗时
        long start = System.nanoTime();
        Set<String> keys = redisTemplate.keys("freight:*");
        long end = System.nanoTime();

        // 3. 输出结果
        double costMs = (end - start) / 1_000_000.0;
        int size = keys != null ? keys.size() : 0;
        System.out.printf("匹配到 %d 个键，KEYS 耗时: %.3f ms%n", size, costMs);
    }
    @Test
    public void testKeysPerformance2() {
        String listKey = "freight:2068882907082412035:2068882907082412034";
        stringRedisTemplate.opsForSet().add(FREIGHT_A2B_KEYS, listKey);
    }
    @Test
    public void initTruckFullLoadTestData() {
        String listKey = "freight:2068882907082412035:2068882907082412034";
        final int totalItems = 10000;
        // Pipeline 每批次提交数量，避免单次管道内存过大
        final int batchSize = 500;

        System.out.println("开始写入 " + totalItems + " 条满载测试货物数据...");
        long startTime = System.currentTimeMillis();

        // 1. 先将 List Key 注册到 Set 中（对应 SADD 操作）
        stringRedisTemplate.opsForSet().add(FREIGHT_A2B_KEYS, listKey);

        // 2. 使用 Pipeline 批量 RPUSH
        for (int batchStart = 0; batchStart < totalItems; batchStart += batchSize) {
            int currentBatchEnd = Math.min(batchStart + batchSize, totalItems);

            int finalBatchStart = batchStart;
            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                byte[] rawKey = redisTemplate.getStringSerializer().serialize(listKey);
                for (int i = finalBatchStart; i < currentBatchEnd; i++) {
                    // 手动拼接 JSON 以精确匹配 RPUSH 原始格式（含 @class）
                    String json = String.format(
                            "{\"@class\":\"com.github.computer114514.transport.domain.dto.FreightDTO\"," +
                                    "\"waybillId\":%d," +
                                    "\"weight\":50," +
                                    "\"volume\":1000," +
                                    "\"itemInfo\":\"满载测试货物\"}",
                            829070824120L + i
                    );
                    byte[] rawValue = redisTemplate.getStringSerializer().serialize(json);
                    connection.listCommands().rPush(rawKey, rawValue);
                }
                return null;
            });

            System.out.printf("  已写入 %d / %d 条%n", currentBatchEnd, totalItems);
        }

        long costMs = System.currentTimeMillis() - startTime;
        System.out.printf("写入完成！共 %d 条，耗时 %d ms%n", totalItems, costMs);
    }
}