package com.lostandfound.model;

import java.time.LocalDateTime;

public class LostItem extends Item {
    private String ownerID;
    private String uniqueMarks;

    public LostItem(String itemID, String category, String description, LocalDateTime date, String place, String ownerID, String uniqueMarks) {
        super(itemID, category, description, date, place);
        this.ownerID = ownerID;
        this.uniqueMarks = uniqueMarks;
    }

    // Getters
    public String getOwnerID() { return ownerID; }
    public String getUniqueMarks() { return uniqueMarks; }

    // Method from Class Diagram (Logic will be in a service/app class)
    public void reportLost() {
        System.out.println("Lost Item ID: " + getItemID() + " reported by: " + ownerID);
    }

    @Override
    public String getSummary() {
        return "LOST: " + getCategory() + " on " + getDate().toLocalDate() + " at " + getPlace() + ". Unique Marks: " + uniqueMarks;
    }
}