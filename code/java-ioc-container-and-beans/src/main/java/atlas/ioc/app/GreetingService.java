package atlas.ioc.app;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    private final MessageFormatter formatter;
    private final Clock clock;

    public GreetingService(@Qualifier("formal") MessageFormatter formatter, Clock clock) {
        this.formatter = formatter;
        this.clock = clock;
    }

    public String greet(String name) {
        return formatter.format(name) + " (" + clock.instant() + ")";
    }
}
