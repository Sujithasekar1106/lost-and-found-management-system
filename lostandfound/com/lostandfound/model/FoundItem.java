package com.lostandfound.model;

import java.time.LocalDateTime;

public class FoundItem extends Item {
    private String finderContact;
    private String imagePath;

    public FoundItem(String itemID, String category, String description, LocalDateTime date, String place, String finderContact, String imagePath) {
        super(itemID, category, description, date, place);
        this.finderContact = finderContact;
        this.imagePath = imagePath;
    }

    // Getters
    public String getFinderContact() { return finderContact; }
    public String getImagePath() { return imagePath; }

    // Method from Class Diagram (Logic will be in a service/app class)
    public void reportFound() {
        System.out.println("Found Item ID: " + getItemID() + " reported. Finder Contact: " + finderContact);
    }

    @Override
    public String getSummary() {
        return "FOUND: " + getCategory() + " on " + getDate().toLocalDate() + " at " + getPlace() + ". Image: " + imagePath;
    }
}
