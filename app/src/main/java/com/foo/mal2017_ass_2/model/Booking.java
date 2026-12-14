package com.foo.mal2017_ass_2.model;

public class Booking {
    private int id;
    private String roomName;
    private String userEmail;
    private String userName;
    private String date;        // e.g. "2026-12-15"
    private String startTime;   // 24h format e.g. "10:00"
    private String endTime;     // 24h format e.g. "11:00"
    private String requestType; // "BOOKING" or "CANCELLATION"
    private String status;      // "Pending", "Approved", "Rejected", "Cancelled"
    private String notes;

    public Booking(int id, String roomName, String userEmail, String userName,
                   String date, String startTime, String endTime,
                   String requestType, String status, String notes) {
        this.id = id;
        this.roomName = roomName;
        this.userEmail = userEmail;
        this.userName = userName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.requestType = requestType;
        this.status = status;
        this.notes = notes;
    }

    public int getId() { return id; }
    public String getRoomName() { return roomName; }
    public String getUserEmail() { return userEmail; }
    public String getUserName() { return userName; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getRequestType() { return requestType; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
}