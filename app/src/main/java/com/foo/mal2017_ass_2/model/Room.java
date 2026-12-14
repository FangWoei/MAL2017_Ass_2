package com.foo.mal2017_ass_2.model;

public class Room {
    private int id;
    private String name;
    private String type;     // "Meeting" or "Seminar"
    private int capacity;
    private String status;   // "Vacant" or "Booked"

    public Room(int id, String name, String type, int capacity, String status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getCapacity() { return capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}