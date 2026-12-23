package bible.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
public class AuditConfiguration {

    @Bean
    @Profile("dev | default")
    AuditSink consoleAuditSink() {
        return new AuditSink("console");
    }

    @Bean
    @Profile("prod & !staging")
    AuditSink durableAuditSink() {
        return new AuditSink("durable");
    }
}
