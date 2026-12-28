package atlas.ioc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanCurrentlyInCreationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Fallback;
import org.springframework.context.annotation.Primary;

class InjectionTest {

    interface Sender {
        String id();
    }

    @Configuration(proxyBeanMethods = false)
    static class SenderConfiguration {

        @Bean
        @Primary
        Sender first() {
            return () -> "first";
        }

        @Bean
        @Fallback
        Sender fallback() {
            return () -> "fallback";
        }

        @Bean
        @Qualifier("sms")
        Sender sms() {
            return () -> "sms";
        }
    }

    static class Consumer {

        final Sender sender;
        final List<Sender> senders;
        final Map<String, Sender> senderMap;
        Sender qualifiedSender;

        Consumer(Sender sender, List<Sender> senders, Map<String, Sender> senderMap) {
            this.sender = sender;
            this.senders = senders;
            this.senderMap = senderMap;
        }

        @Autowired
        void useQualifiedSender(@Qualifier("sms") Sender sms) {
            this.qualifiedSender = sms;
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class FallbackConfiguration {

        @Bean
        Sender regular() {
            return () -> "regular";
        }

        @Bean
        @Fallback
        Sender fallback() {
            return () -> "fallback";
        }
    }

    static class SingleConsumer {

        final Sender sender;

        SingleConsumer(Sender sender) {
            this.sender = sender;
        }
    }

    static class OptionalFieldBean {

        @Autowired(required = false)
        Sender sender;
    }

    static class EmptyCollectionBean {

        final List<Sender> senders;

        EmptyCollectionBean(List<Sender> senders) {
            this.senders = senders;
        }
    }

    static class CycleA {

        CycleA(CycleB b) {
        }
    }

    static class CycleB {

        CycleB(CycleA a) {
        }
    }

    @Test
    void primaryQualifierCollectionsAndMapAreResolvedByType() {
        try (AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(SenderConfiguration.class, Consumer.class)) {
            Consumer consumer = ctx.getBean(Consumer.class);
            assertThat(consumer.sender.id()).isEqualTo("first");
            assertThat(consumer.senders).extracting(Sender::id)
                    .containsExactlyInAnyOrder("first", "fallback", "sms");
            assertThat(consumer.senderMap).containsOnlyKeys("first", "fallback", "sms");
            assertThat(consumer.senderMap.get("sms").id()).isEqualTo("sms");
            assertThat(consumer.qualifiedSender.id()).isEqualTo("sms");
        }
    }

    @Test
    void singleRegularBeanWinsOverFallbackCandidate() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(
                FallbackConfiguration.class, SingleConsumer.class)) {
            assertThat(ctx.getBean(SingleConsumer.class).sender.id()).isEqualTo("regular");
        }
    }

    @Test
    void optionalFieldStaysNullAndSingleConstructorResolvesEmptyCollection() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(
                OptionalFieldBean.class, EmptyCollectionBean.class)) {
            assertThat(ctx.getBean(OptionalFieldBean.class).sender).isNull();
            assertThat(ctx.getBean(EmptyCollectionBean.class).senders).isEmpty();
        }
    }

    @Test
    void constructorCycleFailsWhenCircularReferencesAreDisabled() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            ctx.setAllowCircularReferences(false);
            ctx.register(CycleA.class, CycleB.class);
            assertThatThrownBy(ctx::refresh)
                    .isInstanceOf(BeansException.class)
                    .hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
        }
    }
}
