package atlas.ioc.app;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("formal")
public class FormalMessageFormatter implements MessageFormatter {

    @Override
    public String format(String name) {
        return "Hello, " + name;
    }
}
