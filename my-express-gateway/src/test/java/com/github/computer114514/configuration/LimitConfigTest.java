package com.github.computer114514.configuration;

import cn.hutool.http.HttpRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SpringBootTest
@Slf4j
class LimitConfigTest {
    @Test
    public void GatewayIpLimitTest() throws Exception {
        //这个类是可以派发任务的线程池。定义200个线程
        String pre=" 22412050";
        ExecutorService executorService = Executors.newFixedThreadPool(200);
        //给线程派一个任务清单，防止测试框架执行完任务分配就直接退出，必须等到这个任务清单完成才能退出，没有这个对象junit直接结束代码
        int total = 150;
        CountDownLatch countDownLatch = new CountDownLatch(total);
        //循环200次，派发200个任务
        for (int i = 0; i < total; i++) {
            //try就是发请求
            //不能直接用循环变量，lambda内部必须使用final,大概是不允许修改吧
            executorService.execute(
                    ()->{
                        try{
                            String url = "http://localhost:8080/manager/truck/getPage";
                            int s = HttpRequest.get(url)
                                    .form("pageSize",10)
                                    .form("pageNum",1)
                                    .header("Authorization", "Bearer "+"eyJhbGciOiJIUzUxMiJ9.eyJuYW1lIjoi5Y-y6JKC6IqsIiwiaW1hZ2UiOiJodHRwczovL3RzZTMtbW0uY24uYmluZy5uZXQvdGgvaWQvT0lQLUMuZlFla2YtNTdkaDl3UUVXbUpXdFRNd0hhSlo_dz0xNDYmaD0xODYmYz03JnI9MCZvPTcmZHByPTEuNCZwaWQ9MS43JnJtPTMiLCJpZCI6MSwiYWNjb3VudCI6ImppbnNhaXlhbmciLCJpYXQiOjE3OTMyNDAxNTIsInN1YiI6IjEiLCJleHAiOjE3OTMyNzYxNTJ9.310K2ByjGQehbcf86Z1JYvonsyNi8fAWvzidpSrChQgHYYkglflSHez9uxUxSe_gZE1fTEur4eWDiPvTuYqjdg")
                                    .execute()
                                    .getStatus();
                            if(s!=200){
                                log.info("请求状态{}", s);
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
            );
        }
        //等待所有任务完成
        countDownLatch.await();
        executorService.shutdown();

    }
}