package com.github.computer114514.base.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.base.service.service.StatsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
@Slf4j
@SpringBootTest
class StatsServiceImplTest {
    @Resource
    private StatsService statsService;
    //测试缓存穿透
    //通过发送无数个不存在的id，一直打数据库
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Test
    public void CachePenetrationTest() throws Exception {
        //这个类是可以派发任务的线程池。定义200个线程
        String pre=" 22412050";
        ExecutorService executorService = Executors.newFixedThreadPool(200);
        //给线程派一个任务清单，防止测试框架执行完任务分配就直接退出，必须等到这个任务清单完成才能退出，没有这个对象junit直接结束代码
        int total = 10000;
        CountDownLatch countDownLatch = new CountDownLatch(total);
        int count = 0;
        //循环200次，派发200个任务
        for (int i = 0; i < total; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            final int index=1;
            executorService.execute(
                ()->{
                }
            );
            try{
                String url = StrUtil.format("http://localhost:8107/base/stats/organ/{}", pre + index);
                String s = HttpUtil.get(url);
                if(ObjectUtil.isNull(JSONUtil.parseObj(s).get("transportTaskCount"))){
                    count++;
                }
            }catch(Exception e) {
                log.error("请求错误{}", e.getMessage());
            }
            finally
             {
                //finally就是任务清单划掉
                countDownLatch.countDown();
            }

        }
        System.out.println("误判个数：" + count);
        //等待所有任务完成
        countDownLatch.await();
        executorService.shutdown();

    }
    //测试缓存穿透对照组
    //正常业务，发送几个正常的id
    @Test
    public void CachePenetrationNormalTest() throws Exception {
        //这个类是可以派发任务的线程池。定义200个线程
        ExecutorService executorService = Executors.newFixedThreadPool(200);
        //给线程派一个任务清单，防止测试框架执行完任务分配就直接退出，必须等到这个任务清单完成才能退出，没有这个对象junit直接结束代码
        int total = 100000;
        CountDownLatch countDownLatch = new CountDownLatch(total);
        //真实bid数据池
        String[] realBids = {
                "2068882907082412035", "2068882907082412033", "2068882907082412034",
                "2068878997680754690", "2068879176823709699", "2068879663379767300",
                "2069645937386848258", "2069650771896827906", "2069652937449537538",
                "2072573857432477698", "2072575862523699201", "2079816586306658305",
                "2097573895454515201", "2097574617512845314"
        };
        //循环派发任务
        for (int i = 0; i < total; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            final int index = i;
            executorService.execute(
                    () -> {
                        try {
                            //从真实数据中随机取一个bid
                            String bid = realBids[index % realBids.length];
                            String url = StrUtil.format("http://localhost:8107/base/stats/organ/{}", bid);
                            HttpUtil.get(url);
                        } finally {
                            //finally就是任务清单划掉
                            countDownLatch.countDown();
                        }
                    }
            );
        }
        //等待所有任务完成
        countDownLatch.await();
        executorService.shutdown();
    }

    /**
     * 测试缓存击穿问题，缓存失效时大量请求打入数据库
     * @throws Exception
     */
    @Test
    public void CacheBreakDownTest() throws Exception {
        //这个类是可以派发任务的线程池。定义200个线程
        ExecutorService executorService = Executors.newFixedThreadPool(200);
        //给线程派一个任务清单，防止测试框架执行完任务分配就直接退出，必须等到这个任务清单完成才能退出，没有这个对象junit直接结束代码
        int total = 100000;
        CountDownLatch countDownLatch = new CountDownLatch(total);
        //循环200次，派发200个任务
        for (int i = 0; i < total; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            executorService.execute(
                    ()->{
                        try{
                            String url = StrUtil.format("http://localhost:8107/base/stats/organ/{}", "2068882907082412035");
                            String s = HttpUtil.get(url);
                            JSONObject entries = JSONUtil.parseObj(s);
                            if(entries.getInt("transportTaskCount")==null){
                                System.out.println("结果是:"+s);
                            }
                        }finally {
                            countDownLatch.countDown();
                        }
                    }
            );
        }
        countDownLatch.await();
        executorService.shutdown();
    }

    /**
     * 测试redis超时时间脚本，就是stringredistemplate发送一个请求，然后记录起止时间，然后输出
     */
    @Test
    public void RedisTimeoutTest() {
        long startTime = System.currentTimeMillis();
        try {
            stringRedisTemplate.opsForValue().get("test");
        } finally {
            long endTime = System.currentTimeMillis();
            System.out.println("Redis timeout test: " + (endTime - startTime) + "ms");
        }
    }

    @Test
    public void fusingTest() throws InterruptedException {
        //这个类是可以派发任务的线程池。定义200个线程
        ExecutorService executorService = Executors.newFixedThreadPool(200);
        //给线程派一个任务清单，防止测试框架执行完任务分配就直接退出，必须等到这个任务清单完成才能退出，没有这个对象junit直接结束代码
        int total = 5;
        CountDownLatch countDownLatch = new CountDownLatch(total);
        //循环200次，派发200个任务
        for (int i = 0; i < total; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            executorService.execute(
                    ()->{
                        statsService.getOrganStats(2068882907082412035L);
                    }
            );
        }
        Thread.sleep(35000);
        for (int i = 0; i < total; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            executorService.execute(
                    ()->{
                        statsService.getOrganStats(2068882907082412035L);
                    }
            );
        }
        Thread.sleep(2000);
        for (int i = 0; i < 2; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            executorService.execute(
                    ()->{
                        statsService.getOrganStats(2068882907082412035L);
                    }
            );
        }

        countDownLatch.await();
        executorService.shutdown();
    }


}