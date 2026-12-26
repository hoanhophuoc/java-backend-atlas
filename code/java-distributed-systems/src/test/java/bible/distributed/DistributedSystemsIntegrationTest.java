package bible.distributed;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
public abstract class DistributedSystemsIntegrationTest {

    @DynamicPropertySource
    static void registerContainerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> Containers.POSTGRES.getJdbcUrl());
        registry.add("spring.datasource.username", () -> Containers.POSTGRES.getUsername());
        registry.add("spring.datasource.password", () -> Containers.POSTGRES.getPassword());
        registry.add("spring.data.redis.host", () -> Containers.REDIS.getHost());
        registry.add("spring.data.redis.port", () -> Containers.REDIS.getMappedPort(6379));
        registry.add("catalog.cache.ttl-ms", () -> "2000");
        registry.add("catalog.cache.negative-ttl-ms", () -> "300");
    }
}
