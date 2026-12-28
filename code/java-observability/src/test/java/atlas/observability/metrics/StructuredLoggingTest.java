package atlas.observability.metrics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "management.tracing.sampling.probability=1.0",
        "management.tracing.export.otlp.enabled=false",
        "management.otlp.metrics.export.enabled=false",
        "management.logging.export.otlp.enabled=false"
})
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class StructuredLoggingTest {

    private static final String TRACE_ID = "0af7651916cd43dd8448eb211c80319c";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void writesEcsJsonLogsWithTraceCorrelation(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/catalog/42")
                        .header("traceparent", "00-" + TRACE_ID + "-b7ad6b7169203331-01"))
                .andExpect(status().isOk());

        assertThat(output.getOut())
                .contains("\"log\":{\"level\":\"INFO\"")
                .contains("\"service\":{\"name\":\"java-observability\"")
                .contains("catalog lookup completed")
                .contains("\"traceId\":\"")
                .contains("\"spanId\":\"");
    }
}
