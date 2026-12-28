package atlas.craft.review;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReviewAndGitWorkflowTest {

    private static final String VALID_DESCRIPTION = """
            ## Problem
            Pricing rules are hard to test.
            ## Change
            Extract policies behind interfaces.
            ## Tests
            ./gradlew test
            ## Rollback
            Revert the commit.
            """;

    @Test
    void parsesConventionalCommitWithScopeAndBreakingFooter() {
        ConventionalCommit commit = ConventionalCommit.parse(
                "feat(pricing): add VIP policy\n\nDetails.\n\nBREAKING CHANGE: retire legacy method");
        assertEquals("feat", commit.type());
        assertEquals("pricing", commit.scope());
        assertEquals("add VIP policy", commit.description());
        assertTrue(commit.breaking());
        assertEquals("MAJOR", commit.semverImpact());
    }

    @Test
    void mapsCommitTypesToSemverImpactAndBreakingHeader() {
        assertEquals("PATCH", ConventionalCommit.parse("fix: correct rounding").semverImpact());
        assertEquals("MINOR", ConventionalCommit.parse("feat: add coupon cap").semverImpact());
        assertEquals("NONE", ConventionalCommit.parse("refactor: extract policy").semverImpact());
        assertEquals("MAJOR", ConventionalCommit.parse("refactor!: rename public type").semverImpact());
    }

    @Test
    void rejectsMalformedCommitHeaders() {
        assertThrows(IllegalArgumentException.class, () -> ConventionalCommit.parse(""));
        assertThrows(IllegalArgumentException.class, () -> ConventionalCommit.parse("Update things"));
        assertThrows(IllegalArgumentException.class, () -> ConventionalCommit.parse("feat(Pricing): bad scope"));
        assertThrows(IllegalArgumentException.class, () -> ConventionalCommit.parse("feat: add period."));
    }

    @Test
    void approvesSmallWellDescribedPullRequest() {
        PullRequestPolicy.PullRequest pr = new PullRequestPolicy.PullRequest(
                "feat(pricing): add VIP policy", VALID_DESCRIPTION, 6, 180, "#42", true, null);
        PullRequestPolicy.ReviewResult result = new PullRequestPolicy().evaluate(pr);
        assertTrue(result.approved());
        assertTrue(result.blockers().isEmpty());
    }

    @Test
    void blocksOversizedPullRequest() {
        PullRequestPolicy.PullRequest pr = new PullRequestPolicy.PullRequest(
                "refactor: split module", VALID_DESCRIPTION, 26, 501, "#7", false, "existing integration tests");
        PullRequestPolicy.ReviewResult result = new PullRequestPolicy().evaluate(pr);
        assertFalse(result.approved());
        assertEquals(2, result.blockers().stream().filter(blocker -> blocker.contains("split")).count());
        assertFalse(result.suggestions().isEmpty());
    }

    @Test
    void blocksMissingDescriptionSections() {
        PullRequestPolicy.PullRequest pr = new PullRequestPolicy.PullRequest(
                "chore: update docs", "## Problem\nOnly a problem.", 2, 20, null, false, null);
        PullRequestPolicy.ReviewResult result = new PullRequestPolicy().evaluate(pr);
        assertFalse(result.approved());
        assertTrue(result.blockers().stream().anyMatch(blocker -> blocker.contains("'Change'")));
        assertTrue(result.blockers().stream().anyMatch(blocker -> blocker.contains("'Tests'")));
        assertTrue(result.blockers().stream().anyMatch(blocker -> blocker.contains("'Risk'")));
    }

    @Test
    void requiresIssueAndTestsForFeatureOrFixButNotChore() {
        PullRequestPolicy policy = new PullRequestPolicy();
        PullRequestPolicy.PullRequest feature = new PullRequestPolicy.PullRequest(
                "feat: add export", VALID_DESCRIPTION, 2, 30, null, false, null);
        PullRequestPolicy.ReviewResult featureResult = policy.evaluate(feature);
        assertTrue(featureResult.blockers().stream().anyMatch(blocker -> blocker.contains("link an issue")));
        assertTrue(featureResult.blockers().stream().anyMatch(blocker -> blocker.contains("test evidence")));

        PullRequestPolicy.PullRequest chore = new PullRequestPolicy.PullRequest(
                "chore: rename internal field", VALID_DESCRIPTION, 2, 30, null, false, null);
        assertTrue(policy.evaluate(chore).approved());
    }

    @Test
    void reviewChecklistKeepsReadabilityNonBlocking() {
        ReviewChecklist checklist = new ReviewChecklist();
        assertTrue(checklist.items().stream()
                .filter(item -> item.category() == ReviewChecklist.Category.READABILITY)
                .noneMatch(ReviewChecklist.Item::blocking));
        assertTrue(checklist.blockingItems().stream()
                .anyMatch(item -> item.category() == ReviewChecklist.Category.ROLLBACK));
    }

    @Test
    void validatesShortLivedBranchNames() {
        ReviewChecklist checklist = new ReviewChecklist();
        assertTrue(checklist.validateBranchName("feat/pricing-policy").isEmpty());
        assertTrue(checklist.validateBranchName("main").isEmpty());
        assertFalse(checklist.validateBranchName("Feature/Bad_Name").isEmpty());
        assertFalse(checklist.validateBranchName("").isEmpty());
    }
}
