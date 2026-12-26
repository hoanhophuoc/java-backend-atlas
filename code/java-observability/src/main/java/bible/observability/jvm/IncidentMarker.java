package bible.observability.jvm;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;

@Name(JfrRecorder.MARKER_EVENT)
@Label("Incident marker")
@Description("Application diagnostic checkpoint recorded in a Flight Recorder file")
@Category({"Bible", "Observability"})
public final class IncidentMarker extends Event {

    @Label("Incident")
    public String incident;

    @Label("Step")
    public int step;
}
