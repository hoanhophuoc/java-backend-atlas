package bible.java25.jfr;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;

@Name(JfrWorkload.EVENT_NAME)
@Label("Workload")
@Description("Application workload marker recorded by the verified example")
@Category({"Bible", "Performance"})
public final class WorkloadEvent extends Event {

    @Label("Task")
    public String task;

    @Label("Items")
    public int items;
}
