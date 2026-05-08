package com.slotsync.model;

import java.math.BigDecimal;

public class Service {
    private int id;
    private String name;
    private String category;
    private int durationMinutes;
    private BigDecimal price;
    private String status; // ACTIVE / INACTIVE

    public Service() {}

    public Service(int id, String name, String category, int durationMinutes,
                   BigDecimal price, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public String toString() { return name + " (" + category + ")"; }
}
