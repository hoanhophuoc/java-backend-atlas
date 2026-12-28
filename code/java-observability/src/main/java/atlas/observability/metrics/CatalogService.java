package atlas.observability.metrics;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    public static final String OBSERVATION_NAME = "catalog.find";

    private final ObservationRegistry observationRegistry;

    public CatalogService(ObservationRegistry observationRegistry) {
        this.observationRegistry = observationRegistry;
    }

    public Optional<String> find(String id) {
        return Observation.createNotStarted(OBSERVATION_NAME, observationRegistry)
                .lowCardinalityKeyValue("catalog.route", "/api/catalog/{id}")
                .observe(() -> lookup(id));
    }

    private Optional<String> lookup(String id) {
        if (id == null || id.isBlank() || !id.chars().allMatch(Character::isDigit)) {
            return Optional.empty();
        }
        return Optional.of("Book " + id);
    }
}
