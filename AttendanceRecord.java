import java.util.Date;
import java.util.Map;

import java.io.Serializable;

public class AttendanceRecord implements Serializable {

    private int id;
    private String subject;
    private Date date;
    private Map<Integer, Boolean> attendanceMap;

    public AttendanceRecord(int id, String subject, Date date, Map<Integer, Boolean> attendanceMap) {
        this.id = id;
        this.subject = subject;
        this.date = date;
        this.attendanceMap = attendanceMap;
    }

    public int getId() { return id; }
    public String getSubject() { return subject; }
    public Date getDate() { return date; }
    public Map<Integer, Boolean> getAttendanceMap() { return attendanceMap; }
}
