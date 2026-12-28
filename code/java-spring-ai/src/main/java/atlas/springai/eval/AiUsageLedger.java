package atlas.springai.eval;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.metadata.Usage;

/**
 * Tracks token usage and estimated cost per tenant, feature, and model.
 * Rates are sample configuration values; wire real provider prices from configuration.
 */
public class AiUsageLedger {

    public record Pricing(BigDecimal inputPerMillionUsd, BigDecimal outputPerMillionUsd) {
    }

    public record UsageRecord(String tenantId, String feature, String model,
            int promptTokens, int completionTokens, BigDecimal costUsd) {
        public int totalTokens() {
            return promptTokens + completionTokens;
        }
    }

    private static final BigDecimal ONE_MILLION = BigDecimal.valueOf(1_000_000);

    private final Map<String, Pricing> pricing;
    private final BigDecimal budgetUsd;
    private final List<UsageRecord> records = new ArrayList<>();

    public AiUsageLedger() {
        this(Map.of("local-balanced", new Pricing(new BigDecimal("0.50"), new BigDecimal("1.50")),
                "scripted", new Pricing(new BigDecimal("0.20"), new BigDecimal("0.60"))),
                new BigDecimal("10.00"));
    }

    public AiUsageLedger(Map<String, Pricing> pricing, BigDecimal budgetUsd) {
        this.pricing = new LinkedHashMap<>(pricing);
        this.budgetUsd = budgetUsd;
    }

    public UsageRecord record(String tenantId, String feature, String model, Usage usage) {
        if (usage == null) {
            return null;
        }
        int prompt = usage.getPromptTokens() == null ? 0 : usage.getPromptTokens();
        int completion = usage.getCompletionTokens() == null ? 0 : usage.getCompletionTokens();
        Pricing rate = pricing.getOrDefault(model, pricing.getOrDefault("local-balanced",
                new Pricing(new BigDecimal("1.00"), new BigDecimal("3.00"))));
        BigDecimal cost = BigDecimal.valueOf(prompt).multiply(rate.inputPerMillionUsd())
                .add(BigDecimal.valueOf(completion).multiply(rate.outputPerMillionUsd()))
                .divide(ONE_MILLION, 8, RoundingMode.HALF_UP);
        UsageRecord record = new UsageRecord(tenantId, feature, model, prompt, completion, cost);
        records.add(record);
        return record;
    }

    public List<UsageRecord> records() {
        return List.copyOf(records);
    }

    public BigDecimal costForTenant(String tenantId) {
        return records.stream()
                .filter(record -> record.tenantId().equals(tenantId))
                .map(UsageRecord::costUsd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int tokensForFeature(String feature) {
        return records.stream()
                .filter(record -> record.feature().equals(feature))
                .mapToInt(UsageRecord::totalTokens)
                .sum();
    }

    public void enforceBudget(String tenantId) {
        if (costForTenant(tenantId).compareTo(budgetUsd) > 0) {
            throw new BudgetExceededException("Tenant " + tenantId + " exceeded AI budget of $" + budgetUsd);
        }
    }

    public BigDecimal budgetUsd() {
        return budgetUsd;
    }

    public static class BudgetExceededException extends RuntimeException {
        public BudgetExceededException(String message) {
            super(message);
        }
    }
}
