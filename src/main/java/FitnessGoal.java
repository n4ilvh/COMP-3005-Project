public class FitnessGoal {
    private int memberID;
    private float targetWeight, targetBFP, targetPace;
    private String otherGoal, status;

    public FitnessGoal() {
    }

    /* Setters */

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public void setTargetWeight(float targetWeight) {
        this.targetWeight = targetWeight;
    }

    public void setTargetBFP(float targetBFP) {
        this.targetBFP = targetBFP;
    }

    public void setTargetPace(float targetPace) {
        this.targetPace = targetPace;
    }

    public void setOtherGoal(String otherGoal) {
        this.otherGoal = otherGoal;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /* Getters */

    public int getMemberID() {
        return memberID;
    }

    public float getTargetWeight() {
        return targetWeight;
    }

    public float getTargetBFP() {
        return targetBFP;
    }

    public float getTargetPace() {
        return targetPace;
    }

    public String getOtherGoal() {
        return otherGoal;
    }

    public String getStatus() {
        return status;
    }

    /**
     * Creates a String representation of the fitness goal's information.
     * @return fitness goal
     */
    @Override
    public String toString() {
        return "Current Fitness Goal:\n" +
                "   Weight (kg): " + targetWeight + "\n" +
                "   Body fat percentage: " + targetBFP + "\n" +
                "   Pace (min/km): " + targetPace + "\n" +
                "   Other goal: " + otherGoal + "\n" +
                "   Status: " + status + "\n";
    }
}
