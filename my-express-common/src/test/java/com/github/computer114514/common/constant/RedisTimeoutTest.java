package com.github.computer114514.common.constant;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;
import io.lettuce.core.TimeoutOptions;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

public class RedisTimeoutTest {

    // Redis 连接参数（与 docker-compose.yml 中的 redis 容器一致）
    private static final String HOST = "localhost";
    private static final int PORT = 6379;
    private static final String PASSWORD = "123456";

    @Test
    public void testLettuceTimeout() {
        RedisStandaloneConfiguration standalone =
                new RedisStandaloneConfiguration(HOST, PORT);
        standalone.setPassword(RedisPassword.of(PASSWORD));

        LettuceClientConfiguration clientConfig =
                LettuceClientConfiguration.builder()
                        .commandTimeout(Duration.ofSeconds(3))
                        .clientOptions(ClientOptions.builder()
                                .socketOptions(SocketOptions.builder()
                                        .connectTimeout(Duration.ofSeconds(1))
                                        .build())
                                .timeoutOptions(TimeoutOptions.builder()
                                        .fixedTimeout(Duration.ofSeconds(3))
                                        .build())
                                .build())
                        .build();

        LettuceConnectionFactory factory =
                new LettuceConnectionFactory(standalone, clientConfig);
        factory.afterPropertiesSet();

        // 左侧已声明类型参数，右侧使用钻石操作符 <> 由编译器推断即可
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.afterPropertiesSet();

        long start = System.currentTimeMillis();
        try {
            template.opsForValue().get("test");
        } catch (Exception e) {
            System.out.println("失败, 耗时=" + (System.currentTimeMillis() - start) + "ms");
        } finally {
            factory.destroy();
        }
    }
}
