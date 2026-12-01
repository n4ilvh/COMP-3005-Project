import java.sql.Timestamp;

public class HealthMetric {
    private int metricID, memberID;
    private float weight, bfp, pace;
    private String notes;
    private Timestamp recordedAt;

    public HealthMetric() {
    }

    /* Setters */

    public void setRecordedAt(Timestamp recordedAt) {
        this.recordedAt = recordedAt;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setPace(float pace) {
        this.pace = pace;
    }

    public void setBfp(float bfp) {
        this.bfp = bfp;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public void setMetricID(int metricID) {
        this.metricID = metricID;
    }

    /* Getters */

    public int getMetricID() {
        return metricID;
    }

    public int getMemberID() {
        return memberID;
    }

    public float getWeight() {
        return weight;
    }

    public float getBfp() {
        return bfp;
    }

    public float getPace() {
        return pace;
    }

    public String getNotes() {
        return notes;
    }

    public Timestamp getRecordedAt() {
        return recordedAt;
    }

    /**
     * Creates a String representation of the health metric's information.
     * @return health metric
     */
    @Override
    public String toString() {
        return "Last Health Metric:\n" +
                "   Weight (kg): " + weight + "\n" +
                "   Body fat percentage: " + bfp + "\n" +
                "   Pace (min/km): " + pace + "\n" +
                "   Notes: " + notes + "\n" +
                "   Recorded at: " + recordedAt.toString() + "\n";
    }
}
