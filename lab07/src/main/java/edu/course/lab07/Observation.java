package edu.course.lab07;

public class Observation {
    private final String id;
    private final String source;
    private final String label;
    private final int featureCount;
    private final ObservationStatus status;

    public Observation(String id, String source, String label,
                       int featureCount, ObservationStatus status) {
        if (id == null || id.isBlank()
                || source == null || source.isBlank()
                || label == null || label.isBlank()
                || featureCount < 0 || status == null) {
            throw new IllegalArgumentException("Invalid observation data");
        }

        this.id = id;
        this.source = source;
        this.label = label;
        this.featureCount = featureCount;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getSource() {
        return source;
    }

    public String getLabel() {
        return label;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public ObservationStatus getStatus() {
        return status;
    }
}