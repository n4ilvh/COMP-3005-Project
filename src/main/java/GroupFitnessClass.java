/**
 * Class for Group Fitness Class information, used in TrainerDAO.
 */

import java.sql.Timestamp;

public class GroupFitnessClass {
    //variables for Group Fitness Class
    private int classID, roomID, capacity;
    private Timestamp startAt, endAt;
    private String className, status;

    public GroupFitnessClass() {
    }

    /* Setters */

    public void setClassID(int classID) {
        this.classID = classID;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public void setRoomID(int roomID) {
        this.roomID = roomID;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setStartAt(Timestamp startAt) {
        this.startAt = startAt;
    }

    public void setEndAt(Timestamp endAt) {
        this.endAt = endAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /* Getters */

    public int getClassID() {
        return classID;
    }

    public int getRoomID() {
        return roomID;
    }

    public int getCapacity() {
        return capacity;
    }

    public Timestamp getStartAt() {
        return startAt;
    }

    public Timestamp getEndAt() {
        return endAt;
    }

    public String getClassName() {
        return className;
    }

    public String getStatus() {
        return status;
    }
}
