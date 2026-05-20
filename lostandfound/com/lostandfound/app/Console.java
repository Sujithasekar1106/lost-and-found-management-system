package com.lostandfound.app;

import com.lostandfound.model.FoundItem;
import com.lostandfound.model.LostItem;
import com.lostandfound.model.User;
// REMOVED: import com.lostandfound.model.User.Role;
import com.lostandfound.service.MatchingModule;
import com.lostandfound.storage.StorageManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Optional;

public class Console {
    
    private final Scanner scanner = new Scanner(System.in);
    private final StorageManager storageManager = new StorageManager();
    private final MatchingModule matchingModule = new MatchingModule();
    private User loggedInUser = null;
    private int nextLostItemId = 1;
    private int nextFoundItemId = 1;

    public static void main(String[] args) {
        System.out.println("--- Smart Lost & Found Management System Initiated (CLI) ---");
        new Console().run();
    }

    public void run() {
        // --- QR Integration Module Simulation ---
        System.out.println("\n---------------------------------------------------------");
        System.out.println("🔗 QR Integration Module: System Access Point");
        System.out.println("---------------------------------------------------------");
        System.out.println("To access the system, users scan a physical QR code.");
        System.out.println("Encoded URL (Backend Target): http://ssn.edu.in/lost-and-found-cli");
        System.out.println("---------------------------------------------------------");
        
        while (loggedInUser == null) {
            System.out.println("\n===== AUTHENTICATION MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": handleLogin(); break;
                case "2": handleRegistration(); break;
                case "3": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
        
        // After successful login
        mainMenu();
    }
    
    // --- Authentication Methods (User Module) ---

    private void handleLogin() {
        System.out.print("Enter SSN Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        Optional<User> userOpt = storageManager.loadUsers().stream()
            .filter(u -> u.getEmail().equalsIgnoreCase(email) && u.login(password))
            .findFirst();

        if (userOpt.isPresent()) {
            loggedInUser = userOpt.get();
            // FIXED: Removed loggedInUser.getRole()
            System.out.println("\n🔑 Login Successful! Welcome, " + loggedInUser.getName() + "."); 
        } else {
            System.out.println("\n❌ Login Failed. Invalid email or password.");
        }
    }

    private void handleRegistration() {
        System.out.println("\n===== REGISTRATION =====");
        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter SSN Email (@ssn.edu.in required): ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (!User.validateEmail(email)) {
            System.out.println("❌ Registration Failed: Invalid email format or domain not @ssn.edu.in.");
            return;
        }

        String userID = "U" + (storageManager.loadUsers().size() + 1);
        // CONSTRUCTOR CALL UPDATED: Removed role argument
        User newUser = new User(userID, name, email, password); 
        storageManager.saveUser(newUser);
        System.out.println("✅ Registration Successful! User ID: " + userID + ". Please log in.");
    }

    // --- Main Application Menu (Dynamic Role Selection) ---
    private void mainMenu() {
        while (true) {
            // FIXED: Used name instead of getRole()
            System.out.println("\n===== MAIN MENU (" + loggedInUser.getName() + ") ====="); 
            System.out.println("1. Report FOUND Item (Act as Finder)");
            System.out.println("2. Report LOST Item & Search Matches (Act as Seeker)");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");
            
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": handleFoundItemReport(); break;
                case "2": handleLostItemReportAndSearch(); break;
                case "3":
                    loggedInUser = null;
                    System.out.println("Logged out successfully.");
                    run(); 
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    // --- Found Item Module ---

    private void handleFoundItemReport() {
        System.out.println("\n===== REPORT FOUND ITEM =====");
        System.out.print("Category (e.g., Bag, ID Card): ");
        String category = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Place Found: ");
        String place = scanner.nextLine();
        // Image Upload Simulation (User provides path)
        System.out.print("Image File Path (e.g., C:/Images/bag.jpg): "); 
        String imagePath = scanner.nextLine(); 

        try {
            String itemID = "F" + nextFoundItemId++;
            FoundItem newItem = new FoundItem(
                itemID, 
                category, 
                description, 
                LocalDateTime.now(), 
                place, 
                loggedInUser.getEmail(), // Finder contact is the logged-in user's email
                imagePath
            );
            storageManager.saveFound(newItem);
            System.out.println("✅ Found item reported successfully! Item ID: " + itemID);

        } catch (Exception e) {
            System.out.println("❌ Error saving item: " + e.getMessage());
        }
    }

    // --- Lost Item Module & Matching/AI Verification ---

    private void handleLostItemReportAndSearch() {
        System.out.println("\n===== REPORT LOST ITEM =====");
        System.out.print("Category (e.g., Bag, ID Card): ");
        String category = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Place Lost: ");
        String place = scanner.nextLine();
        // Crucial data for AI verification
        System.out.print("Unique Marks/Secret Detail (e.g., Brand, Scratch Color): "); 
        String uniqueMarks = scanner.nextLine(); 

        try {
            String itemID = "L" + nextLostItemId++;
            LostItem lostItem = new LostItem(
                itemID, 
                category, 
                description, 
                LocalDateTime.now(), 
                place, 
                loggedInUser.getUserID(), // Seeker ID
                uniqueMarks
            );
            storageManager.saveLost(lostItem);
            System.out.println("✅ Lost item reported successfully! Item ID: " + itemID);
            
            // Immediately attempt search
            searchAndClaim(lostItem);

        } catch (Exception e) {
            System.out.println("❌ Error saving item: " + e.getMessage());
        }
    }
    
    private void searchAndClaim(LostItem lostItem) {
        System.out.println("\n--- Searching for Matches (Matching Module) ---");
        List<FoundItem> matches = matchingModule.matchLostToFound(lostItem);

        if (matches.isEmpty()) {
            System.out.println("🔍 No immediate matches found based on Category/Location/Date.");
            return;
        }

        System.out.println("🔍 Found " + matches.size() + " potential match(es).");
        for (int i = 0; i < matches.size(); i++) {
            System.out.printf("[%d] ID: %s | Category: %s | Place: %s\n", 
                (i + 1), matches.get(i).getItemID(), matches.get(i).getCategory(), matches.get(i).getPlace());
        }
        
        System.out.print("Enter the number of the item you want to claim (0 to skip): ");
        String line = scanner.nextLine();
        int claimChoice = 0;
        try {
            claimChoice = Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Skipping claim process.");
            return;
        }


        if (claimChoice > 0 && claimChoice <= matches.size()) {
            FoundItem itemToClaim = matches.get(claimChoice - 1);
            handleAIVerification(lostItem, itemToClaim);
        }
    }

    private void handleAIVerification(LostItem lostItem, FoundItem itemToClaim) {
        System.out.println("\n--- AI Verification Module ---");
        System.out.println("Claiming Found Item ID: " + itemToClaim.getItemID());
        
        // 1. Generate Questions
        List<String> questions = matchingModule.getAiModule().generateQuestions(itemToClaim);
        List<String> claimantAnswers = new ArrayList<>();

        System.out.println("Please answer the following questions to prove ownership:");
        for (String question : questions) {
            System.out.print("Q: " + question + " A: ");
            claimantAnswers.add(scanner.nextLine());
        }

        // 2. Attempt Claim
        String result = matchingModule.attemptClaim(lostItem, itemToClaim, claimantAnswers);
        
        // 3. Display Result
        System.out.println("\n" + result);
    }
}