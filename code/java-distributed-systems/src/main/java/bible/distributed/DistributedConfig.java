package bible.distributed;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DistributedConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
