package bible.career.interview;

import java.util.List;

public record DesignAnswer(
        String prompt,
        List<String> functionalRequirements,
        List<String> nonFunctionalRequirements,
        List<String> assumptions,
        List<String> estimates,
        List<String> apiAndDataModel,
        List<String> diagram,
        List<String> deepDive,
        List<String> failuresAndConsistency,
        List<String> security,
        List<String> tradeOffs,
        List<String> evolution) {

    public DesignAnswer {
        prompt = requireText(prompt, "prompt");
        functionalRequirements = copy(functionalRequirements);
        nonFunctionalRequirements = copy(nonFunctionalRequirements);
        assumptions = copy(assumptions);
        estimates = copy(estimates);
        apiAndDataModel = copy(apiAndDataModel);
        diagram = copy(diagram);
        deepDive = copy(deepDive);
        failuresAndConsistency = copy(failuresAndConsistency);
        security = copy(security);
        tradeOffs = copy(tradeOffs);
        evolution = copy(evolution);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    private static List<String> copy(List<String> value) {
        return value == null ? List.of() : List.copyOf(value);
    }
}
