package atlas.distributed.consistency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class QuorumTest {

    @Test
    void majorityQuorumRequiresThreeOfFiveNodes() {
        Quorum quorum = new Quorum(5);

        assertThat(quorum.majority()).isEqualTo(3);
        assertThat(quorum.readQuorum()).isEqualTo(3);
        assertThat(quorum.writeQuorum()).isEqualTo(3);
        assertThat(quorum.toleratesFailures(2)).isTrue();
        assertThat(quorum.toleratesFailures(3)).isFalse();
    }

    @Test
    void readAndWriteQuorumsIntersectOnlyWhenTheirSumExceedsNodes() {
        Quorum quorum = new Quorum(5);

        assertThat(quorum.readWriteIntersect(quorum.readQuorum(), quorum.writeQuorum())).isTrue();
        assertThat(quorum.readWriteIntersect(2, 3)).isFalse();
        assertThat(new Quorum(1).majority()).isEqualTo(1);
        assertThat(new Quorum(4).majority()).isEqualTo(3);
        assertThatThrownBy(() -> new Quorum(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
