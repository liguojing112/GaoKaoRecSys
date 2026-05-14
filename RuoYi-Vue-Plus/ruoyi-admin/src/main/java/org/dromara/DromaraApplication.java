package org.dromara;

import org.dromara.gaokao.config.EmbeddedPostgresInitializer;
import org.dromara.gaokao.config.EmbeddedRedisInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 启动程序
 *
 * @author Lion Li
 */

@SpringBootApplication
public class DromaraApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(DromaraApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        // 注册内嵌 Redis 和 PostgreSQL 初始化器
        application.addInitializers(new EmbeddedRedisInitializer());
        application.addInitializers(new EmbeddedPostgresInitializer());
        application.run(args);
        System.out.println("(♥◠‿◠)ﾉﾞ  RuoYi-Vue-Plus启动成功   ლ(´ڡ`ლ)ﾞ");
    }

}
