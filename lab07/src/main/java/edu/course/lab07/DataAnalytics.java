package edu.course.lab07;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {
    public List<Observation> filterByStatus(
            List<Observation> observations,
            ObservationStatus status) {
        return observations.stream()
                .filter(o -> o.getStatus() == status)
                .toList();
    }

    public List<String> sortedLabels(List<Observation> observations) {
        return observations.stream()
                .map(o -> o.getLabel().trim().toUpperCase())
                .distinct()
                .sorted()
                .toList();
    }

    public Map<String, Long> countByLabel(
            List<Observation> observations) {
        return observations.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getLabel().trim().toUpperCase(),
                        Collectors.counting()
                ));
    }

    public Optional<Observation> findMaxFeatureCount(
            List<Observation> observations) {
        return observations.stream()
                .max(Comparator.comparingInt(
                        Observation::getFeatureCount
                ));
    }

    public List<Observation> sortedByFeatureCountThenId(
            List<Observation> observations) {
        return observations.stream()
                .sorted(
                        Comparator.comparingInt(
                                Observation::getFeatureCount
                        ).thenComparing(Observation::getId)
                )
                .toList();
    }
}