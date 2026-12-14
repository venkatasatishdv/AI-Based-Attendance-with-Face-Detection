package com.example;

public class AttendanceRecord {
    private final String studentId;
    private final String studentName;
    private final String date;
    private final String time;
    private final String status;

    public AttendanceRecord(String studentId, String studentName,
                            String date, String time, String status) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
}
