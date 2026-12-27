package bible.springai.tools;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ToolAuditLog {

    public record Entry(String tool, String tenantId, String userId, String outcome, String detail) {
    }

    private final List<Entry> entries = new CopyOnWriteArrayList<>();

    public void record(String tool, String tenantId, String userId, String outcome, String detail) {
        entries.add(new Entry(tool, tenantId, userId, outcome, detail));
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }

    public long count(String outcome) {
        return entries.stream().filter(entry -> entry.outcome().equals(outcome)).count();
    }
}
