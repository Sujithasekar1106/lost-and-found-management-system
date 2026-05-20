package com.lostandfound.storage;

import com.lostandfound.model.User;
import com.lostandfound.model.LostItem;
import com.lostandfound.model.FoundItem;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    // File paths (Simplified implementation for demonstration)
    private static final String USER_FILE = "users.ser";
    private static final String LOST_FILE = "lostitems.ser";
    private static final String FOUND_FILE = "founditems.ser";

    // --- User Storage Methods ---
    
    // Saves a user by appending to the list and re-saving the entire list
    public void saveUser(User user) { // Matches saveUser(User) from Class Diagram
        List<User> users = loadUsers();
        users.add(user);
        saveListToFile(users, USER_FILE);
        System.out.println("User saved: " + user.getName());
    }

    // Loads all users from the file
    public List<User> loadUsers() { // Matches loadUser(): List<User>
        return loadListFromFile(USER_FILE);
    }

    // --- Lost Item Storage Methods ---

    public void saveLost(LostItem lostItem) { // Matches saveLost(LostItem)
        List<LostItem> items = loadLost();
        items.add(lostItem);
        saveListToFile(items, LOST_FILE);
    }

    public List<LostItem> loadLost() { // Matches loadLost(): List<LostItem>
        return loadListFromFile(LOST_FILE);
    }

    // --- Found Item Storage Methods ---

    public void saveFound(FoundItem foundItem) { // Matches saveFound(FoundItem)
        List<FoundItem> items = loadFound();
        items.add(foundItem);
        saveListToFile(items, FOUND_FILE);
    }

    public List<FoundItem> loadFound() { // Matches loadFound(): List<FoundItem>
        return loadListFromFile(FOUND_FILE);
    }

    // --- Generic File Utility Methods ---
    
    // Saves a list of objects to a file using serialization
    private <T extends Serializable> void saveListToFile(List<T> list, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println("Error saving data to " + filename + ": " + e.getMessage());
        }
    }

    // Loads a list of objects from a file using deserialization
    private <T extends Serializable> List<T> loadListFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            // Suppress the unchecked cast warning since we control the file contents
            @SuppressWarnings("unchecked")
            List<T> list = (List<T>) ois.readObject();
            return list;
        } catch (FileNotFoundException e) {
            // File not found, return an empty list (first run scenario)
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data from " + filename + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}