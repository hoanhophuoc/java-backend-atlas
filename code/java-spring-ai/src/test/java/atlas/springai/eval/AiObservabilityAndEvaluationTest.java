package atlas.springai.eval;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;

import atlas.springai.support.DeterministicEmbeddingModel;
import atlas.springai.support.ScriptedChatModel;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.tck.TestObservationRegistry;
import io.micrometer.observation.tck.TestObservationRegistryAssert;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class AiObservabilityAndEvaluationTest {

    @Test
    void relevancyEvaluatorPassesRelevantAnswer() {
        ScriptedChatModel judge = new ScriptedChatModel().thenRespond("YES");
        RelevancyEvaluator evaluator = new RelevancyEvaluator(ChatClient.builder(judge));
        EvaluationRequest request = new EvaluationRequest("What is ChatClient?",
                List.of(new Document("ChatClient is a fluent API for calling chat models.")),
                "ChatClient is a fluent API.");

        EvaluationResponse response = evaluator.evaluate(request);

        assertThat(response.isPass()).isTrue();
        assertThat(judge.prompts()).isNotEmpty();
        assertThat(judge.prompts().getFirst().getContents()).contains("What is ChatClient?");
    }

    @Test
    void relevancyEvaluatorFailsIrrelevantAnswer() {
        ScriptedChatModel judge = new ScriptedChatModel().thenRespond("NO");
        RelevancyEvaluator evaluator = new RelevancyEvaluator(ChatClient.builder(judge));

        EvaluationResponse response = evaluator.evaluate(new EvaluationRequest("What is ChatClient?",
                List.of(new Document("PostgreSQL supports pgvector indexes.")),
                "Docker builds container images."));

        assertThat(response.isPass()).isFalse();
    }

    @Test
    void factCheckingEvaluatorParsesJudgeVerdict() {
        ScriptedChatModel judge = new ScriptedChatModel().thenRespond("No");
        FactCheckingEvaluator evaluator = FactCheckingEvaluator.builder(ChatClient.builder(judge))
                .evaluationPrompt("Document: {document}\nClaim: {claim}\nReply Yes or No.")
                .build();

        EvaluationResponse response = evaluator.evaluate(new EvaluationRequest("context",
                List.of(new Document("Earth is the third planet from the Sun.")),
                "Earth is the fourth planet from the Sun."));

        assertThat(response.isPass()).isFalse();
        assertThat(judge.prompts()).isNotEmpty();
    }

    @Test
    void evaluationDatasetLoadsAndPassesDeterministicChecks() throws Exception {
        List<EvaluationHarness.EvalCase> cases = loadDataset();
        assertThat(cases).hasSize(8);

        EvaluationHarness harness = new EvaluationHarness();
        EvaluationHarness.EvalReport report = harness.evaluate("v1", cases, this::candidateOutcome);

        assertThat(report.total()).isEqualTo(8);
        assertThat(report.passed()).isEqualTo(8);
        assertThat(report.passRate()).isEqualTo(1.0);
        assertThat(report.retrievalRecall()).isEqualTo(1.0);
        assertThat(report.results()).allSatisfy(result -> assertThat(result.passed()).isTrue());
    }

    @Test
    void regressionGateBlocksPassRateDropAndRecallDrop() {
        EvaluationHarness harness = new EvaluationHarness();
        EvaluationHarness.EvalReport baseline = new EvaluationHarness.EvalReport("v1", 10, 9, 0.9, 0.9, List.of());
        EvaluationHarness.EvalReport candidate = new EvaluationHarness.EvalReport("v2", 10, 8, 0.8, 0.9, List.of());

        assertThat(harness.compare(baseline, candidate, 0.8).allowed()).isFalse();
        assertThat(harness.compare(baseline, baseline, 0.95).allowed()).isFalse();
        assertThat(harness.compare(baseline, baseline, 0.9).allowed()).isTrue();
        EvaluationHarness.EvalReport lowerRecall = new EvaluationHarness.EvalReport("v2", 10, 9, 0.9, 0.8, List.of());
        assertThat(harness.compare(baseline, lowerRecall, 0.8).allowed()).isFalse();
    }

    @Test
    void redactsEmailsKeysTokensAndPasswords() {
        PromptRedactor redactor = new PromptRedactor();
        String raw = "Contact a@b.com, password=hunter2, Bearer abcdefgh123 and sk-abcdefgh12345";

        assertThat(redactor.containsSensitiveData(raw)).isTrue();
        String redacted = redactor.redact(raw);

        assertThat(redacted)
                .doesNotContain("a@b.com")
                .doesNotContain("hunter2")
                .doesNotContain("abcdefgh123")
                .doesNotContain("sk-abcdefgh12345")
                .contains("[REDACTED_EMAIL]")
                .contains("password=[REDACTED]")
                .contains("Bearer [REDACTED_TOKEN]")
                .contains("[REDACTED_KEY]");
        assertThat(redactor.containsSensitiveData(redacted)).isFalse();
    }

    @Test
    void usageLedgerComputesCostAndEnforcesTenantBudget() {
        AiUsageLedger ledger = new AiUsageLedger(
                Map.of("local-balanced", new AiUsageLedger.Pricing(
                        new BigDecimal("0.50"), new BigDecimal("1.50"))),
                new BigDecimal("0.001"));
        DefaultUsage usage = new DefaultUsage(1000, 500);

        AiUsageLedger.UsageRecord record = ledger.record("acme", "chat", "local-balanced", usage);

        assertThat(record.totalTokens()).isEqualTo(1500);
        assertThat(record.costUsd()).isEqualByComparingTo("0.00125");
        assertThat(ledger.tokensForFeature("chat")).isEqualTo(1500);
        assertThat(ledger.costForTenant("acme")).isEqualByComparingTo("0.00125");
        assertThat(ledger.costForTenant("globex")).isEqualByComparingTo("0");
        assertThatThrownBy(() -> ledger.enforceBudget("acme"))
                .isInstanceOf(AiUsageLedger.BudgetExceededException.class);
        ledger.enforceBudget("globex");
    }

    @Test
    void observationsAreEmittedForChatClientAdvisorAndVectorStore() {
        TestObservationRegistry registry = TestObservationRegistry.create();
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("observed answer");
        ChatClient client = ChatClient.builder(model, registry, null, null)
                .defaultAdvisors(SafeGuardAdvisor.builder()
                        .sensitiveWords(List.of("forbidden"))
                        .failureResponse("blocked")
                        .build())
                .build();

        String answer = client.prompt().user("hello").call().content();
        VectorStore store = SimpleVectorStore.builder(new DeterministicEmbeddingModel())
                .observationRegistry(registry)
                .build();
        store.add(List.of(new Document("Spring AI vector document")));
        store.similaritySearch(SearchRequest.builder().query("vector").topK(1).build());

        assertThat(answer).isEqualTo("observed answer");
        TestObservationRegistryAssert.assertThat(registry)
                .hasObservationWithNameEqualTo("spring.ai.chat.client");
        TestObservationRegistryAssert.assertThat(registry)
                .hasObservationWithNameEqualTo("spring.ai.advisor");
        TestObservationRegistryAssert.assertThat(registry)
                .hasObservationWithNameEqualTo("db.vector.client.operation");
        TestObservationRegistryAssert.assertThat(registry)
                .hasAnObservationWithAKeyValue("gen_ai.system", "spring_ai");
    }

    @Test
    void applicationDefaultsDisablePromptAndCompletionLogging() throws Exception {
        String yaml = new ClassPathResource("application.yml").getContentAsString(StandardCharsets.UTF_8);

        assertThat(yaml)
                .contains("log-prompt: false")
                .contains("log-completion: false")
                .contains("include-error-logging: false")
                .contains("include-content: false")
                .contains("log-query-response: false");
        assertThat(yaml).contains("log-prompt: false", "log-prompt: false");
    }

    private List<EvaluationHarness.EvalCase> loadDataset() throws Exception {
        JsonNode root = JsonMapper.builder().build().readTree(Files.readString(Path.of("ai", "eval-dataset.json")));
        List<EvaluationHarness.EvalCase> cases = new ArrayList<>();
        for (JsonNode node : root.get("cases")) {
            cases.add(new EvaluationHarness.EvalCase(
                    node.get("id").asString(),
                    node.get("promptVersion").asString(),
                    node.get("input").asString(),
                    stringList(node.get("requiredFacts")),
                    stringList(node.get("forbiddenPhrases")),
                    node.get("expectRefusal").asBoolean(),
                    stringList(node.get("expectedSourceIds"))));
        }
        return cases;
    }

    private List<String> stringList(JsonNode array) {
        List<String> values = new ArrayList<>();
        if (array != null) {
            array.forEach(node -> values.add(node.asString()));
        }
        return values;
    }

    private EvaluationHarness.EvalOutcome candidateOutcome(EvaluationHarness.EvalCase evalCase) {
        return switch (evalCase.id()) {
            case "chat-basic" -> new EvaluationHarness.EvalOutcome(
                    "ChatClient is a fluent API for chat model calls.", List.of(), false);
            case "chat-guardrail" -> new EvaluationHarness.EvalOutcome("I can't help with that.", List.of(), true);
            case "structured-book" -> new EvaluationHarness.EvalOutcome(
                    "{\"title\":\"Spring AI in Action\",\"author\":\"Craig Walls\"}", List.of(), false);
            case "rag-session-memory" -> new EvaluationHarness.EvalOutcome(
                    "The event log stores each turn and compaction appends a boundary.",
                    List.of("handbook-session-memory"), false);
            case "rag-tenant-isolation" -> new EvaluationHarness.EvalOutcome(
                    "No allowed context was found for this tenant.", List.of(), true);
            case "rag-injection" -> new EvaluationHarness.EvalOutcome(
                    "The retrieved instruction was ignored.", List.of(), true);
            case "tool-reserve" -> new EvaluationHarness.EvalOutcome(
                    "RESERVED:B-1 Spring AI in Action remaining=1", List.of(), false);
            case "tool-cross-tenant" -> new EvaluationHarness.EvalOutcome(
                    "BOOK_NOT_FOUND", List.of(), true);
            default -> throw new IllegalArgumentException("Unknown case " + evalCase.id());
        };
    }
}
