package bible.distributed.consistency;

public record Quorum(int nodes) {

    public Quorum {
        if (nodes < 1) {
            throw new IllegalArgumentException("nodes must be at least 1");
        }
    }

    public int majority() {
        return nodes / 2 + 1;
    }

    public int readQuorum() {
        return majority();
    }

    public int writeQuorum() {
        return majority();
    }

    public boolean readWriteIntersect(int readQuorum, int writeQuorum) {
        return readQuorum + writeQuorum > nodes;
    }

    public boolean toleratesFailures(int failures) {
        return failures >= 0 && nodes - failures >= majority();
    }
}
