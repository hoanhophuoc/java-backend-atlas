package atlas.career.levels;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Reference matrix for the lab. Real organizations replace expectations with their own calibrated rubric.
 */
public final class LevelMatrix {

    private final Map<CareerLevel, Map<Competency, String>> expectations;

    public LevelMatrix(List<LevelExpectation> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException("entries are required");
        }
        Map<CareerLevel, Map<Competency, String>> copy = new EnumMap<>(CareerLevel.class);
        for (LevelExpectation entry : entries) {
            if (entry == null) {
                throw new IllegalArgumentException("expectation entry is required");
            }
            copy.computeIfAbsent(entry.level(), _unused -> new EnumMap<>(Competency.class))
                    .put(entry.competency(), entry.expectation());
        }
        this.expectations = copy;
    }

    public static LevelMatrix referenceMatrix() {
        List<LevelExpectation> entries = new ArrayList<>();
        for (CareerLevel level : CareerLevel.values()) {
            for (Competency competency : Competency.values()) {
                entries.add(new LevelExpectation(level, competency, reference(level, competency)));
            }
        }
        return new LevelMatrix(entries);
    }

    private static String reference(CareerLevel level, Competency competency) {
        return switch (level) {
            case JUNIOR -> switch (competency) {
                case TECHNICAL_DEPTH -> "Writes readable Java 27 code and applies Spring Boot conventions with guidance";
                case DELIVERY -> "Completes small, tested changes on time and asks early when blocked";
                case DESIGN -> "Implements an agreed design and explains local trade-offs";
                case QUALITY -> "Writes focused tests and responds to review feedback";
                case OPERATIONS -> "Uses logs, metrics, and runbooks to diagnose routine issues";
                case SECURITY -> "Applies input validation, secret handling, and dependency rules";
                case COLLABORATION -> "Shares context early and works constructively in the team";
                case COMMUNICATION -> "Writes clear updates and documents decisions in the change";
                case MENTORING -> "Learns from reviews and helps peers with basic questions";
                case OWNERSHIP -> "Follows through on assigned work and surfaces risks";
            };
            case MID -> switch (competency) {
                case TECHNICAL_DEPTH -> "Designs and implements features using current Java and Spring patterns";
                case DELIVERY -> "Owns a feature from refinement through rollout and follow-up";
                case DESIGN -> "Breaks a feature into seams and APIs with explicit trade-offs";
                case QUALITY -> "Improves test coverage and prevents repeat defects";
                case OPERATIONS -> "Instruments features and handles production issues within the team";
                case SECURITY -> "Threat-models feature changes and applies secure defaults";
                case COLLABORATION -> "Coordinates across roles to unblock delivery";
                case COMMUNICATION -> "Turns ambiguous requests into written scope and options";
                case MENTORING -> "Mentors juniors through pairing and actionable reviews";
                case OWNERSHIP -> "Identifies nearby problems and proposes a concrete next step";
            };
            case SENIOR -> switch (competency) {
                case TECHNICAL_DEPTH -> "Sets technical direction for a system with current data and failure models";
                case DELIVERY -> "Leads multi-phase delivery and manages dependencies and risk";
                case DESIGN -> "Owns architecture decisions, deep dives, and evolution plans";
                case QUALITY -> "Raises team quality bars through gates, tests, and review standards";
                case OPERATIONS -> "Owns SLOs, incident response, and reliability improvements";
                case SECURITY -> "Owns security risks and coordinates remediation across services";
                case COLLABORATION -> "Aligns cross-team dependencies and resolves conflicts";
                case COMMUNICATION -> "Writes decision records and communicates trade-offs to all levels";
                case MENTORING -> "Grows mid-level engineers and raises review quality";
                case OWNERSHIP -> "Turns ambiguous domain problems into owned roadmaps";
            };
            case STAFF -> switch (competency) {
                case TECHNICAL_DEPTH -> "Sets domain strategy across teams and evaluates new capabilities";
                case DELIVERY -> "Leads multi-team programs with clear milestones and risk controls";
                case DESIGN -> "Guides organization-level architecture and long-term evolution";
                case QUALITY -> "Builds engineering systems that make quality the default";
                case OPERATIONS -> "Builds reliability practices and incident learning across teams";
                case SECURITY -> "Drives organization-wide security and supply-chain posture";
                case COLLABORATION -> "Creates alignment across teams and stakeholders without authority";
                case COMMUNICATION -> "Communicates strategy and trade-offs to technical and business audiences";
                case MENTORING -> "Multiplies senior engineers and develops future technical leaders";
                case OWNERSHIP -> "Owns high-leverage ambiguous problems with organization-wide impact";
            };
        };
    }

    public Set<Competency> competenciesFor(CareerLevel level) {
        Map<Competency, String> row = expectations.get(level);
        if (row == null) {
            return Set.of();
        }
        return Set.copyOf(row.keySet());
    }

    public String expectation(CareerLevel level, Competency competency) {
        Map<Competency, String> row = expectations.get(level);
        if (row == null || !row.containsKey(competency)) {
            throw new IllegalArgumentException("no expectation for " + level + " / " + competency);
        }
        return row.get(competency);
    }

    public List<String> missingExpectations(CareerLevel level) {
        List<String> missing = new ArrayList<>();
        Map<Competency, String> row = expectations.getOrDefault(level, Map.of());
        for (Competency competency : Competency.values()) {
            String value = row.get(competency);
            if (value == null || value.isBlank()) {
                missing.add(competency.name());
            }
        }
        return missing;
    }

    public List<Competency> gaps(CareerLevel target, Set<Competency> evidenced) {
        if (target == null) {
            throw new IllegalArgumentException("target level is required");
        }
        if (evidenced == null) {
            throw new IllegalArgumentException("evidenced competencies are required");
        }
        Set<Competency> covered = new TreeSet<>(evidenced);
        List<Competency> gaps = new ArrayList<>();
        for (Competency competency : competenciesFor(target)) {
            if (!covered.contains(competency)) {
                gaps.add(competency);
            }
        }
        return gaps;
    }
}
