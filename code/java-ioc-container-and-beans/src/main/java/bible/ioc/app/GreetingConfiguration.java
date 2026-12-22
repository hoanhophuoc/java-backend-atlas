package bible.ioc.app;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GreetingConfiguration {

    @Bean
    public Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-22T00:00:00Z"), ZoneOffset.UTC);
    }
}
