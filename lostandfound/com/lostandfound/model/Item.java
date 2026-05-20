package com.lostandfound.model;

import java.time.LocalDateTime;
import java.io.Serializable;

public abstract class Item implements Serializable {
    private String itemID;
    private String category;
    private String description;
    private LocalDateTime date; // Renamed 'data' to 'date' for clarity
    private String place;

    public Item(String itemID, String category, String description, LocalDateTime date, String place) {
        this.itemID = itemID;
        this.category = category;
        this.description = description;
        this.date = date;
        this.place = place;
    }

    // Getters
    public String getItemID() { return itemID; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
    public String getPlace() { return place; }

    // Abstract method from Class Diagram
    public abstract String getSummary();
}