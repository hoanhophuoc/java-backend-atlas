package bible.craft.review;

import java.util.List;

/** Blocking review categories and a helper for branch naming / merge policy decisions. */
public final class ReviewChecklist {

    public enum Category {
        CORRECTNESS, SECURITY, TESTS, READABILITY, ROLLBACK
    }

    public record Item(String id, Category category, String question, boolean blocking) {
    }

    private static final List<Item> ITEMS = List.of(
            new Item("R1", Category.CORRECTNESS, "Does the change do what the description says, including edge cases?", true),
            new Item("R2", Category.SECURITY, "Are inputs validated and authorization checked at the boundary?", true),
            new Item("R3", Category.TESTS, "Do tests assert behavior and cover the failure path?", true),
            new Item("R4", Category.READABILITY, "Are names and control flow clear without reading the diff history?", false),
            new Item("R5", Category.ROLLBACK, "Is there a rollback or feature-flag path for risky changes?", true)
    );

    public List<Item> items() {
        return ITEMS;
    }

    public List<Item> blockingItems() {
        return ITEMS.stream().filter(Item::blocking).toList();
    }

    public List<String> validateBranchName(String branch) {
        if (branch == null || branch.isBlank()) {
            return List.of("branch name is required");
        }
        if (branch.equals("main") || branch.equals("master")) {
            return List.of();
        }
        if (!branch.matches("(feat|fix|docs|refactor|test|chore)/[a-z0-9][a-z0-9-]*")) {
            return List.of("branch must be '<type>/<kebab-case-name>', was '" + branch + "'");
        }
        return List.of();
    }
}
