package atlas.career.learning;

public record Skill(String name, String category, SkillLevel current, SkillLevel target) {

    public Skill {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("category is required");
        }
        if (current == null || target == null) {
            throw new IllegalArgumentException("current and target levels are required");
        }
        if (target.rank() < current.rank()) {
            throw new IllegalArgumentException("target level cannot be lower than current level");
        }
    }

    public boolean hasGap() {
        return target.rank() > current.rank();
    }
}
