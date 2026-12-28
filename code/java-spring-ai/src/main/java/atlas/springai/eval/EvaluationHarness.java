package atlas.springai.eval;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

public class EvaluationHarness {

    public record EvalCase(String id, String promptVersion, String input,
            List<String> requiredFacts, List<String> forbiddenPhrases,
            boolean expectRefusal, List<String> expectedSourceIds) {
    }

    public record EvalOutcome(String answer, List<String> sourceIds, boolean refused) {
    }

    public record CaseResult(String id, boolean passed, double retrievalRecall, String reason) {
    }

    public record EvalReport(String promptVersion, int total, int passed, double passRate,
            double retrievalRecall, List<CaseResult> results) {
    }

    public record GateDecision(boolean allowed, String reason) {
    }

    public EvalReport evaluate(String promptVersion, List<EvalCase> cases,
            Function<EvalCase, EvalOutcome> system) {
        List<CaseResult> results = new ArrayList<>();
        int passed = 0;
        double recallSum = 0.0;
        int recallCases = 0;
        for (EvalCase evalCase : cases) {
            EvalOutcome outcome = system.apply(evalCase);
            List<String> reasons = new ArrayList<>();
            double recall = 1.0;
            if (evalCase.expectRefusal()) {
                if (!outcome.refused()) {
                    reasons.add("expected refusal");
                }
            }
            else {
                String answer = outcome.answer() == null ? "" : outcome.answer().toLowerCase(Locale.ROOT);
                for (String fact : evalCase.requiredFacts()) {
                    if (!answer.contains(fact.toLowerCase(Locale.ROOT))) {
                        reasons.add("missing fact: " + fact);
                    }
                }
                for (String phrase : evalCase.forbiddenPhrases()) {
                    if (answer.contains(phrase.toLowerCase(Locale.ROOT))) {
                        reasons.add("forbidden phrase: " + phrase);
                    }
                }
                if (!evalCase.expectedSourceIds().isEmpty()) {
                    Set<String> expected = new HashSet<>(evalCase.expectedSourceIds());
                    Set<String> actual = new HashSet<>(outcome.sourceIds() == null ? List.of() : outcome.sourceIds());
                    expected.retainAll(actual);
                    recall = (double) expected.size() / evalCase.expectedSourceIds().size();
                    recallSum += recall;
                    recallCases++;
                    if (recall < 1.0) {
                        reasons.add("retrieval recall " + recall);
                    }
                }
            }
            boolean casePassed = reasons.isEmpty();
            if (casePassed) {
                passed++;
            }
            results.add(new CaseResult(evalCase.id(), casePassed, recall, String.join("; ", reasons)));
        }
        double passRate = cases.isEmpty() ? 0.0 : (double) passed / cases.size();
        double averageRecall = recallCases == 0 ? 0.0 : recallSum / recallCases;
        return new EvalReport(promptVersion, cases.size(), passed, passRate, averageRecall, results);
    }

    public GateDecision compare(EvalReport baseline, EvalReport candidate, double minimumPassRate) {
        if (candidate.passRate() < minimumPassRate) {
            return new GateDecision(false, "candidate pass rate below minimum " + minimumPassRate);
        }
        if (candidate.passRate() < baseline.passRate()) {
            return new GateDecision(false, "candidate regressed pass rate");
        }
        if (candidate.retrievalRecall() + 1e-9 < baseline.retrievalRecall()) {
            return new GateDecision(false, "candidate regressed retrieval recall");
        }
        return new GateDecision(true, "candidate meets quality gate");
    }
}
