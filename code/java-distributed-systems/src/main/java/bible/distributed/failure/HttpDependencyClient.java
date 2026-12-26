package bible.distributed.failure;

import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * HTTP client with explicit connect and read timeouts. A timeout is a budget
 * for the whole dependency call, not only for establishing the connection.
 */
public final class HttpDependencyClient {

    private final RestClient client;

    public HttpDependencyClient(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public String get(String path) {
        return client.get().uri(path).retrieve().body(String.class);
    }
}
