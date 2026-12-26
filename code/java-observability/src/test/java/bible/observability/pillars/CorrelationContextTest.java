package bible.observability.pillars;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class CorrelationContextTest {

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void putsCorrelationIdsInMdcAndClearsThemOnClose() {
        try (CorrelationContext.Scope ignored = CorrelationContext.open("4bf92f3577b34da6a3ce929d0e0e4736", "00f067aa0ba902b7", "req-42")) {
            assertThat(CorrelationContext.traceId()).isEqualTo("4bf92f3577b34da6a3ce929d0e0e4736");
            assertThat(CorrelationContext.spanId()).isEqualTo("00f067aa0ba902b7");
            assertThat(CorrelationContext.requestId()).isEqualTo("req-42");
        }

        assertThat(CorrelationContext.traceId()).isNull();
        assertThat(CorrelationContext.spanId()).isNull();
        assertThat(CorrelationContext.requestId()).isNull();
    }

    @Test
    void nestedScopeRestoresOuterValues() {
        try (CorrelationContext.Scope outer = CorrelationContext.open("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "1111111111111111", "outer")) {
            try (CorrelationContext.Scope inner = CorrelationContext.open("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "2222222222222222", "inner")) {
                assertThat(CorrelationContext.traceId()).isEqualTo("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");
                assertThat(CorrelationContext.requestId()).isEqualTo("inner");
            }
            assertThat(CorrelationContext.traceId()).isEqualTo("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
            assertThat(CorrelationContext.requestId()).isEqualTo("outer");
        }
        assertThat(CorrelationContext.traceId()).isNull();
    }

    @Test
    void derivesRequestIdWhenOnlyTraceAndSpanAreProvided() {
        try (CorrelationContext.Scope ignored = CorrelationContext.open("4bf92f3577b34da6a3ce929d0e0e4736", "00f067aa0ba902b7")) {
            assertThat(CorrelationContext.requestId()).isEqualTo("request-4bf92f35");
        }
    }

    @Test
    void rejectsBlankAndOversizedCorrelationIds() {
        assertThatThrownBy(() -> CorrelationContext.open(" ", "span", "request"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CorrelationContext.open("trace", "span", "x".repeat(65)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
