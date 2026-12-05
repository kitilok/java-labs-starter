package edu.course.lab07;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private List<Observation> createData() {
        return new ArrayList<>(List.of(
                new Observation("003", "camera", "Cat", 20,
                        ObservationStatus.READY),
                new Observation("001", "sensor", "Dog", 10,
                        ObservationStatus.NEW),
                new Observation("002", "camera", "Cat", 30,
                        ObservationStatus.READY),
                new Observation("004", "sensor", "Bird", 10,
                        ObservationStatus.PROCESSING)
        ));
    }

    @Test
    void filterByStatusTest() {
        List<Observation> result = analytics.filterByStatus(
                createData(), ObservationStatus.READY);

        assertEquals(2, result.size());
        assertTrue(result.stream()
                .allMatch(o -> o.getStatus() == ObservationStatus.READY));
    }

    @Test
    void filterEmptyResultTest() {
        assertTrue(analytics.filterByStatus(
                createData(), null).isEmpty());
    }

    @Test
    void sortedLabelsTest() {
        List<String> result = analytics.sortedLabels(createData());

        assertEquals(List.of("BIRD", "CAT", "DOG"), result);
    }

    @Test
    void countByLabelTest() {
        Map<String, Long> result =
                analytics.countByLabel(createData());

        assertEquals(2L, result.get("CAT"));
        assertEquals(1L, result.get("DOG"));
        assertEquals(1L, result.get("BIRD"));
    }

    @Test
    void findMaxFeatureCountTest() {
        var result = analytics.findMaxFeatureCount(createData());

        assertTrue(result.isPresent());
        assertEquals(30, result.get().getFeatureCount());
    }

    @Test
    void findMaxInEmptyListTest() {
        assertTrue(analytics.findMaxFeatureCount(List.of()).isEmpty());
    }

    @Test
    void sortedByFeatureCountThenIdTest() {
        List<Observation> result =
                analytics.sortedByFeatureCountThenId(createData());

        assertEquals(
                List.of("001", "004", "003", "002"),
                result.stream().map(Observation::getId).toList()
        );
    }

    @Test
    void originalListIsNotChangedTest() {
        List<Observation> data = createData();
        List<Observation> original = new ArrayList<>(data);

        analytics.sortedByFeatureCountThenId(data);
        analytics.sortedLabels(data);
        analytics.filterByStatus(data, ObservationStatus.READY);
        analytics.countByLabel(data);

        assertEquals(original, data);
    }

    @Test
    void emptyListTest() {
        List<Observation> empty = List.of();

        assertTrue(analytics.filterByStatus(
                empty, ObservationStatus.READY).isEmpty());
        assertTrue(analytics.sortedLabels(empty).isEmpty());
        assertTrue(analytics.countByLabel(empty).isEmpty());
        assertTrue(analytics.sortedByFeatureCountThenId(empty).isEmpty());
        assertTrue(analytics.findMaxFeatureCount(empty).isEmpty());
    }

    @Test
    void oneElementTest() {
        Observation observation = new Observation(
                "001", "camera", "Cat", 15, ObservationStatus.READY);

        List<Observation> result = analytics.sortedByFeatureCountThenId(
                List.of(observation));

        assertEquals(1, result.size());
        assertEquals("001", result.get(0).getId());
    }
}