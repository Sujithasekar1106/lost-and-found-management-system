package com.lostandfound.service;

import com.lostandfound.model.FoundItem;
import com.lostandfound.model.LostItem;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AIMatchingModule {
    
    // API Key provided by the user (simulated)
    private static final String USER_API_KEY = "AIzaSyD_fsWswyDyQOCeK6OJDjk7raKGZHA5hCI"; 

     public static String getApiKey() {
        return USER_API_KEY;
    }

    public List<String> generateQuestions(FoundItem foundItem) {
        return Arrays.asList(
            "What is the exact color of the " + foundItem.getCategory() + "?", 
            "Describe the unique mark/scratch on the item.", 
            "What was inside the item when it was lost?"
        );
    }

    // New private method for flexible, fuzzy comparison
    private boolean fuzzyContains(String largeText, String smallText) {
        if (largeText == null || smallText == null) return false;
        
        // 1. Clean both strings (remove punctuation, normalize spaces)
        String cleanLarge = largeText.toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", " ").trim();
        String cleanSmall = smallText.toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", " ").trim();
        
        // 2. Split the seeker's key into individual words
        String[] seekerWords = cleanSmall.split("\\s+");

        // 3. Require at least ONE of the seeker's key words to be in the large text
        // This is a basic form of fuzzy matching, prioritizing context over exact phrasing.
        for (String word : seekerWords) {
            // Ignore very common words (e.g., 'a', 'the', 'and') if the key is complex
            if (word.length() > 2 && cleanLarge.contains(word)) {
                return true;
            }
        }
        
        // If the entire cleaned key is found, it's a match
        if (cleanLarge.contains(cleanSmall)) {
            return true;
        }

        return false;
    }


    public boolean verifyAnswers(LostItem lostItem, FoundItem foundItem, List<String> answers, String apiKey) {
        
        // 1. API KEY VALIDATION (Security Gate)
        // Using the user-provided key for demonstration
        if (!USER_API_KEY.equals(apiKey)) {
            System.out.println("AI Verification Failed: Invalid API Key. Secure verification service access DENIED.");
            return false;
        }
        System.out.println("\n--- AI Verification in Progress ---");
        System.out.println("Item Category: " + foundItem.getCategory());
        System.out.println("AI Verification: Secure Token Validated. Proceeding with proprietary matching...");

        // 2. Prepare Data for Comparison
        String seekerUniqueMark = lostItem.getUniqueMarks().toLowerCase().trim(); // Key from the lost person
        String finderDescription = foundItem.getDescription().toLowerCase().trim();
        // Image Path simulates AI Keywords/Tags (e.g., "cat-image-allover-bag")
        String finderImagePath = foundItem.getImagePath().toLowerCase().trim(); 
        String claimantMarkAnswer = answers.get(1).toLowerCase().trim(); 
        
        // 3. MULTI-LAYER EVIDENCE CHECK using the FUZZY matcher
        
        // Check 3a: Does the seeker's mark flexibly match the Finder's general Description?
        boolean matchesDescription = fuzzyContains(finderDescription, seekerUniqueMark);
        
        // Check 3b: Does the seeker's mark flexibly match the Image Metadata (Path/Tags)?
        // This uses the path string (simulated AI tags) for flexibility
        boolean matchesImagePath = fuzzyContains(finderImagePath, seekerUniqueMark); 

        // Check 3c: Does the claimant's answer flexibly confirm the unique mark?
        boolean claimantConfirmsMark = fuzzyContains(claimantMarkAnswer, seekerUniqueMark);

        System.out.println("\n--- Verification Check Summary ---");
        System.out.println("Mark matches Finder's Description (Fuzzy): " + matchesDescription);
        System.out.println("Mark matches Image Metadata (Fuzzy): " + matchesImagePath);
        System.out.println("Claimant confirms Mark in Q2 (Fuzzy): " + claimantConfirmsMark);
        
        // Final Decision: Must pass ALL three tests.
        if (matchesDescription && matchesImagePath && claimantConfirmsMark) {
            System.out.println("\nAI Verification Succeeded. Access Granted.");
            return true;
        } else {
            System.out.println("\nAI Verification Failed. One or more unique security criteria did not match using flexible logic.");
            return false;
        }
    }
}