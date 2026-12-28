package atlas.ioc;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

class ScopesAndLifecycleTest {

    static class EventLog {

        private final List<String> events = new ArrayList<>();

        void add(String event) {
            events.add(event);
        }

        List<String> events() {
            return List.copyOf(events);
        }
    }

    static class ManagedResource implements InitializingBean, DisposableBean {

        private final EventLog log;

        ManagedResource(EventLog log) {
            this.log = log;
            log.add("constructor");
        }

        @PostConstruct
        void postConstruct() {
            log.add("postConstruct");
        }

        @Override
        public void afterPropertiesSet() {
            log.add("afterPropertiesSet");
        }

        void customInit() {
            log.add("customInit");
        }

        @PreDestroy
        void preDestroy() {
            log.add("preDestroy");
        }

        @Override
        public void destroy() {
            log.add("destroy");
        }

        void customDestroy() {
            log.add("customDestroy");
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class LifecycleConfiguration {

        @Bean
        EventLog eventLog() {
            return new EventLog();
        }

        @Bean(initMethod = "customInit", destroyMethod = "customDestroy")
        ManagedResource managedResource(EventLog eventLog) {
            return new ManagedResource(eventLog);
        }
    }

    static class CloseableResource implements AutoCloseable {

        private final EventLog log;

        CloseableResource(EventLog log) {
            this.log = log;
        }

        @Override
        public void close() {
            log.add("close");
        }
    }

    static class ShutdownResource {

        private final EventLog log;

        ShutdownResource(EventLog log) {
            this.log = log;
        }

        public void shutdown() {
            log.add("shutdown");
        }
    }

    static class NoDestroyResource implements AutoCloseable {

        private final EventLog log;

        NoDestroyResource(EventLog log) {
            this.log = log;
        }

        @Override
        public void close() {
            log.add("no-destroy-close");
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class DestroyInferenceConfiguration {

        @Bean
        EventLog eventLog() {
            return new EventLog();
        }

        @Bean
        CloseableResource closeableResource(EventLog eventLog) {
            return new CloseableResource(eventLog);
        }

        @Bean
        ShutdownResource shutdownResource(EventLog eventLog) {
            return new ShutdownResource(eventLog);
        }

        @Bean(destroyMethod = "")
        NoDestroyResource noDestroyResource(EventLog eventLog) {
            return new NoDestroyResource(eventLog);
        }
    }

    static class PrototypeResource {

        private final EventLog log;

        PrototypeResource(EventLog log) {
            this.log = log;
            log.add("prototype-constructor");
        }

        @PostConstruct
        void postConstruct() {
            log.add("prototype-postConstruct");
        }

        @PreDestroy
        void preDestroy() {
            log.add("prototype-preDestroy");
        }
    }

    static class SingletonHolder {

        private final PrototypeResource injected;
        private final ObjectProvider<PrototypeResource> provider;

        SingletonHolder(PrototypeResource injected, ObjectProvider<PrototypeResource> provider) {
            this.injected = injected;
            this.provider = provider;
        }

        PrototypeResource injected() {
            return injected;
        }

        PrototypeResource fresh() {
            return provider.getObject();
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class PrototypeConfiguration {

        @Bean
        EventLog eventLog() {
            return new EventLog();
        }

        @Bean
        @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
        PrototypeResource prototypeResource(EventLog eventLog) {
            return new PrototypeResource(eventLog);
        }

        @Bean
        SingletonHolder singletonHolder(
                PrototypeResource prototypeResource, ObjectProvider<PrototypeResource> provider) {
            return new SingletonHolder(prototypeResource, provider);
        }
    }

    @Test
    void lifecycleCallbacksRunInDocumentedOrder() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(LifecycleConfiguration.class);
        EventLog log = ctx.getBean(EventLog.class);
        assertThat(log.events()).containsExactly(
                "constructor", "postConstruct", "afterPropertiesSet", "customInit");
        ctx.close();
        assertThat(log.events()).containsExactly(
                "constructor", "postConstruct", "afterPropertiesSet", "customInit",
                "preDestroy", "destroy", "customDestroy");
    }

    @Test
    void closeAndShutdownAreInferredUnlessDestroyMethodIsEmpty() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(DestroyInferenceConfiguration.class);
        EventLog log = ctx.getBean(EventLog.class);
        ctx.close();
        assertThat(log.events()).contains("close", "shutdown");
        assertThat(log.events()).doesNotContain("no-destroy-close");
    }

    @Test
    void prototypeIsInjectedOnceAndDestroyCallbacksAreNotInvoked() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(PrototypeConfiguration.class);
        EventLog log = ctx.getBean(EventLog.class);
        SingletonHolder holder = ctx.getBean(SingletonHolder.class);
        assertThat(holder.injected()).isSameAs(holder.injected());
        PrototypeResource fresh1 = holder.fresh();
        PrototypeResource fresh2 = holder.fresh();
        assertThat(fresh1).isNotSameAs(holder.injected()).isNotSameAs(fresh2);
        assertThat(ctx.getBean(PrototypeResource.class))
                .isNotSameAs(ctx.getBean(PrototypeResource.class));
        assertThat(log.events().stream().filter("prototype-constructor"::equals).count())
                .isEqualTo(5);
        assertThat(log.events().stream().filter("prototype-postConstruct"::equals).count())
                .isEqualTo(5);
        ctx.close();
        assertThat(log.events()).doesNotContain("prototype-preDestroy");
    }
}
