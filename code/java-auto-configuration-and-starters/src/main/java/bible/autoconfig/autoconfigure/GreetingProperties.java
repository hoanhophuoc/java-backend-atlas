package bible.autoconfig.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bible.greeting")
public class GreetingProperties {

    /**
     * Message prefix used when greeting a user.
     */
    private String message = "Hello";

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
