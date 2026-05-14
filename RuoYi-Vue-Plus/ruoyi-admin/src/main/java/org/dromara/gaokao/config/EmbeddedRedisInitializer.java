package org.dromara.gaokao.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import redis.embedded.RedisServer;

/**
 * 内嵌 Redis 启动器
 */
public class EmbeddedRedisInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger log = LoggerFactory.getLogger(EmbeddedRedisInitializer.class);
    private static RedisServer redis;

    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        try {
            startRedis();
            log.info("Embedded Redis ready on port 6379");
        } catch (Exception e) {
            log.error("Failed to start embedded Redis", e);
            throw new RuntimeException("Embedded Redis startup failed", e);
        }
    }

    private void startRedis() throws Exception {
        if (redis != null) return;
        log.info("Starting embedded Redis...");
        redis = new RedisServer(6379);
        redis.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { if (redis != null) redis.stop(); } catch (Exception ignored) {}
        }));
    }
}
