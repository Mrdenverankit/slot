package com.slotsync.model;

import java.sql.Date;
import java.sql.Time;

public class Slot {
    private int id;
    private int serviceId;
    private Date date;
    private Time startTime;
    private Time endTime;
    private int capacity;
    private int bookedCount;

    public Slot() {}

    public Slot(int id, int serviceId, Date date, Time startTime, Time endTime,
                int capacity, int bookedCount) {
        this.id = id;
        this.serviceId = serviceId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.bookedCount = bookedCount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getBookedCount() { return bookedCount; }
    public void setBookedCount(int bookedCount) { this.bookedCount = bookedCount; }

    public boolean isAvailable() { return bookedCount < capacity; }

    @Override public String toString() {
        return startTime + " - " + endTime + (isAvailable() ? "" : " (FULL)");
    }
}
