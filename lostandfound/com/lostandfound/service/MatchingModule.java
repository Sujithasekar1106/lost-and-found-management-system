package com.lostandfound.service;

import com.lostandfound.model.FoundItem;
import com.lostandfound.model.LostItem;
import com.lostandfound.storage.StorageManager; // Assuming StorageManager is in this package

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

// NOTE: No need to import AIMatchingModule here if both are in the same package (com.lostandfound.service)

public class MatchingModule {
    
    private AIMatchingModule aiModule = new AIMatchingModule();
    private StorageManager storage = new StorageManager();

    /**
     * Finds potential matches for a LostItem from all FoundItem records.
     * Matches based on category, location, and a close date/time.
     * @param lostItem The item a user is searching for.
     * @return A list of potentially matching FoundItems.
     */
    public List<FoundItem> matchLostToFound(LostItem lostItem) { 
        List<FoundItem> allFoundItems = storage.loadFound();
        
        List<FoundItem> potentialMatches = allFoundItems.stream()
            .filter(foundItem -> 
                foundItem.getCategory().equalsIgnoreCase(lostItem.getCategory()) &&
                foundItem.getPlace().equalsIgnoreCase(lostItem.getPlace()) &&
                ChronoUnit.DAYS.between(lostItem.getDate().toLocalDate(), foundItem.getDate().toLocalDate()) <= 7
            )
            .collect(Collectors.toList());
            
        System.out.println("\nFound " + potentialMatches.size() + " potential matches for Lost Item ID: " + lostItem.getItemID());
        return potentialMatches;
    }

    /**
     * Reveals the finder's contact information after successful verification.
     * This method orchestrates the AI verification logic.
     * @param foundItem The found item to be claimed.
     * @param verified Boolean indicating if the AI verification was successful.
     * @return The finder's contact string or a failure message.
     */
    public String revealContact(FoundItem foundItem, boolean verified) { 
        if (verified) {
            return "SUCCESS! Finder's Contact: " + foundItem.getFinderContact(); 
        } else {
            return "ACCESS DENIED. Verification failed. Cannot reveal contact information.";
        }
    }
    
    /**
     * **Orchestration Method:** Simulates the full workflow for a lost person claiming an item.
     * @param lostItem The item being claimed.
     * @param foundItem The matched found item.
     * @param answers The answers provided by the person claiming the item.
     * @return The contact information or a failure message.
     */
    public String attemptClaim(LostItem lostItem, FoundItem foundItem, List<String> answers) {
        // Step 1: Verification using AI Module
        // FIX: The call to get the API Key must be static on the AIMatchingModule class.
        boolean verified = aiModule.verifyAnswers(
            lostItem, 
            foundItem, 
            answers, 
            AIMatchingModule.getApiKey() // Calls the static getter method we added to AIMatchingModule
        );
        
        // Step 2: Reveal Contact Module
        return revealContact(foundItem, verified);
    }
    
    public AIMatchingModule getAiModule() {
        return this.aiModule;
    }
}