package atlas.autoconfig.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import atlas.autoconfig.api.GreetingBanner;
import atlas.autoconfig.api.GreetingService;

@AutoConfiguration
@EnableConfigurationProperties(GreetingProperties.class)
public class GreetingAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(GreetingService.class)
    static class GreetingServiceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        GreetingService greetingService(GreetingProperties properties) {
            return new GreetingService(properties.getMessage());
        }
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(
            prefix = "atlas.greeting", name = "banner-enabled", matchIfMissing = true)
    GreetingBanner greetingBanner(GreetingProperties properties) {
        return new GreetingBanner("[" + properties.getMessage() + "]");
    }
}
