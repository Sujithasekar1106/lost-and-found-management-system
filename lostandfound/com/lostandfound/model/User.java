package com.lostandfound.model;

import java.io.Serializable;
import java.util.regex.Pattern; // Added for a slightly more robust check

public class User implements Serializable {
    private String userID;
    private String name;
    private String email;
    private String password;

    public User(String userID, String name, String email, String password) {
        this.userID = userID;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters
    public String getUserID() { return userID; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    public boolean login(String enteredPassword) {
        return this.password.equals(enteredPassword);
    }

    /**
     * Updated static method for email validation.
     * It now ensures the email ends with the required domain: "@ssn.edu.in".
     */
    public static boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        // 1. Check for basic email structure (simplified regex)
        // This ensures it has a local part before the @
        boolean hasBasicStructure = Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$", email);

        // 2. Check for required domain
        boolean hasRequiredDomain = email.toLowerCase().endsWith("@ssn.edu.in");

        return hasBasicStructure && hasRequiredDomain;
    }

    @Override
    public String toString() {
        return "User [ID=" + userID + ", Name=" + name + ", Email=" + email + "]";
    }
}