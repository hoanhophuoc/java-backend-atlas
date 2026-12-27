package bible.springai.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventType;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;

import bible.springai.support.ScriptedChatModel;

class ChatClientsAndModelsTest {

    private SessionService newSessionService() {
        return DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
    }

    @Test
    void sessionMemoryKeepsHistoryForSameSession() {
        ScriptedChatModel model = new ScriptedChatModel()
                .thenRespond("first answer")
                .thenRespond("second answer");
        SessionService sessions = newSessionService();
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(SessionAdvisors.builder(sessions).build())
                .build();

        client.prompt().user("first question").advisors(SessionAdvisors.session("s-1")).call().content();
        client.prompt().user("second question").advisors(SessionAdvisors.session("s-1")).call().content();

        String secondPrompt = model.prompts().get(1).getContents();
        assertThat(secondPrompt)
                .contains("first question")
                .contains("first answer")
                .contains("second question");
        assertThat(sessions.getMessages("s-1")).hasSize(4);
    }

    @Test
    void sessionsAreIsolatedBySessionId() {
        ScriptedChatModel model = new ScriptedChatModel()
                .thenRespond("alpha answer")
                .thenRespond("beta answer");
        SessionService sessions = newSessionService();
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(SessionAdvisors.builder(sessions).build())
                .build();

        client.prompt().user("alpha question").advisors(SessionAdvisors.session("s-alpha")).call().content();
        client.prompt().user("beta question").advisors(SessionAdvisors.session("s-beta")).call().content();

        assertThat(model.prompts().get(1).getContents())
                .contains("beta question")
                .doesNotContain("alpha question")
                .doesNotContain("alpha answer");
    }

    @Test
    void missingSessionIdFailsFast() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("never");
        SessionService sessions = newSessionService();
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(SessionAdvisors.builder(sessions).build())
                .build();

        assertThatThrownBy(() -> client.prompt().user("hello").call().content())
                .isInstanceOf(IllegalStateException.class);
        assertThat(model.callCount()).isZero();
    }

    @Test
    void compactionAppendsBoundaryAndBoundsActiveView() {
        ScriptedChatModel model = new ScriptedChatModel()
                .thenRespond("answer one")
                .thenRespond("answer two")
                .thenRespond("answer three");
        SessionService sessions = newSessionService();
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(SessionAdvisors.builder(sessions)
                        .asyncCompaction(false)
                        .compaction(new TurnCountTrigger(2),
                                WindowCompactionStrategy.builder().lastTurns(1).build())
                        .build())
                .build();

        for (String turn : List.of("one", "two", "three")) {
            client.prompt().user("question " + turn)
                    .advisors(SessionAdvisors.session("s-compact")).call().content();
        }

        List<SessionEvent> events = sessions.getEvents("s-compact");
        long messageEvents = events.stream().filter(event -> event.getType().equals(EventType.MESSAGE)).count();
        assertThat(messageEvents).isEqualTo(6);
        assertThat(events).anyMatch(event -> event.getType().equals(EventType.COMPACTION));
        assertThat(sessions.getActiveMessages("s-compact")).hasSizeLessThan(6);
    }

    @Test
    void primaryFailureFallsBackToSecondaryModel() {
        ScriptedChatModel primary = new ScriptedChatModel()
                .thenThrow(new ModelUnavailableException(429, "rate limited"));
        ScriptedChatModel fallback = new ScriptedChatModel().thenRespond("fallback answer");
        ResilientChatModel resilient = new ResilientChatModel(primary, fallback,
                ex -> ex instanceof ModelUnavailableException unavailable && unavailable.retryable());
        ChatClient client = ChatClient.builder(resilient).build();

        String answer = client.prompt().user("hello").call().content();

        assertThat(answer).isEqualTo("fallback answer");
        assertThat(primary.callCount()).isEqualTo(1);
        assertThat(fallback.callCount()).isEqualTo(1);
    }

    @Test
    void authenticationFailureDoesNotFallBack() {
        ScriptedChatModel primary = new ScriptedChatModel()
                .thenThrow(new ModelUnavailableException(401, "invalid api key"));
        ScriptedChatModel fallback = new ScriptedChatModel().thenRespond("should not run");
        ResilientChatModel resilient = new ResilientChatModel(primary, fallback,
                ex -> ex instanceof ModelUnavailableException unavailable && unavailable.retryable());
        ChatClient client = ChatClient.builder(resilient).build();

        assertThatThrownBy(() -> client.prompt().user("hello").call().content())
                .isInstanceOf(ModelUnavailableException.class);
        assertThat(fallback.callCount()).isZero();
    }

    @Test
    void routesTaskKindsToDifferentModels() {
        ScriptedChatModel cheap = new ScriptedChatModel();
        ScriptedChatModel strong = new ScriptedChatModel();
        ResilientChatModel.ModelRouter router = new ResilientChatModel.ModelRouter(cheap, strong);

        assertThat(router.forTask(ResilientChatModel.TaskKind.CLASSIFY)).isSameAs(cheap);
        assertThat(router.forTask(ResilientChatModel.TaskKind.SYNTHESIZE)).isSameAs(strong);
    }

    @Test
    void customAdvisorsRunInOrderAroundTheModelCall() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("ok");
        List<String> events = new ArrayList<>();
        CallAdvisor first = recordingAdvisor("first", 10, events);
        CallAdvisor second = recordingAdvisor("second", 20, events);
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(first)
                .defaultAdvisors(second)
                .build();

        client.prompt().user("hello").call().content();

        assertThat(events).containsExactly("before:first", "before:second", "after:second", "after:first");
    }

    @Test
    void streamCancellationPropagatesToModelSubscription() {
        ScriptedChatModel model = new ScriptedChatModel().thenStream("one ", "two ", "three");
        ChatClient client = ChatClient.builder(model).build();

        List<String> firstChunk = client.prompt().user("stream").stream().content()
                .take(1)
                .collectList()
                .block();

        assertThat(firstChunk).containsExactly("one ");
        assertThat(model.cancelled()).isTrue();
    }

    private CallAdvisor recordingAdvisor(String name, int order, List<String> events) {
        return new CallAdvisor() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public int getOrder() {
                return order;
            }

            @Override
            public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
                events.add("before:" + name);
                ChatClientResponse response = chain.nextCall(request);
                events.add("after:" + name);
                return response;
            }
        };
    }
}
