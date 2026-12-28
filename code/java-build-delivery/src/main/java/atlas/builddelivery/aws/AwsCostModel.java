package atlas.builddelivery.aws;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class AwsCostModel {

    public record CostLine(String name, double usage, double unitPrice) {

        public double monthlyCost() {
            return usage * unitPrice;
        }
    }

    private final List<CostLine> lines;

    public AwsCostModel(List<CostLine> lines) {
        this.lines = List.copyOf(lines);
    }

    public double total() {
        return round(lines.stream().mapToDouble(CostLine::monthlyCost).sum());
    }

    public double share(String name) {
        double total = total();
        if (total == 0) {
            return 0;
        }
        double line = lines.stream()
                .filter(candidate -> candidate.name().equals(name))
                .mapToDouble(CostLine::monthlyCost)
                .sum();
        return round(line / total);
    }

    public Optional<CostLine> largestDriver() {
        return lines.stream().max(Comparator.comparingDouble(CostLine::monthlyCost));
    }

    public List<CostLine> driversAbove(double threshold) {
        return lines.stream().filter(line -> line.monthlyCost() >= threshold).toList();
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
