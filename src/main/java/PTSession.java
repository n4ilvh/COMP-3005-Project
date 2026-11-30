/**
 * Class for PT Session information, used in TrainerDAO.
 */

import java.sql.Timestamp;

public class PTSession {
    //variables for PT Session
    private int sessionID, roomID, memberID;
    private Timestamp startAt, endAt;
    private String status;

    public PTSession() {
    }

    public void setSessionID(int sessionID) {
        this.sessionID = sessionID;
    }

    public void setRoomID(int roomID) {
        this.roomID = roomID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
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
}
