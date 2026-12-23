package bible.java27;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.ManagementFactory;
import java.net.http.HttpClient;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class Java27PlatformTest {

    @Test
    void runtimeIsJava27() {
        assertEquals(27, Runtime.version().feature());
    }

    @Test
    void httpClientExposesHttp3Version() {
        assertTrue(Arrays.stream(HttpClient.Version.values())
                .anyMatch(version -> version.name().equals("HTTP_3")));
    }

    @Test
    void g1IsDefaultCollectorWhenNoFlagIsGiven() {
        var names = ManagementFactory.getGarbageCollectorMXBeans().stream()
                .map(bean -> bean.getName())
                .toList();
        assertFalse(names.isEmpty());
        assertTrue(names.stream().anyMatch(name -> name.startsWith("G1")), names.toString());
    }
}
