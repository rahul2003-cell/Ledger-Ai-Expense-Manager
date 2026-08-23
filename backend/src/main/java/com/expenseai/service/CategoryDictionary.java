package com.expenseai.service;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vendor/keyword -> category rules used for the offline auto-categorization
 * fallback, and to keep category names consistent across the app.
 */
@Component
public class CategoryDictionary {

    public static final String[] CATEGORIES = {
        "Travel", "Meals", "Software", "Supplies", "Utilities", "Marketing", "Other"
    };

    private static final Map<String, String> KEYWORD_TO_CATEGORY = new LinkedHashMap<>();
    static {
        // Travel
        put("Travel", "airlines", "airline", "flight", "hotel", "marriott", "hilton", "uber", "lyft",
                "taxi", "airbnb", "train", "rental car", "parking");
        // Meals
        put("Meals", "starbucks", "coffee", "restaurant", "cafe", "grill", "kitchen", "diner",
                "doordash", "grubhub", "catering", "lunch", "dinner");
        // Software
        put("Software", "aws", "amazon web services", "azure", "google cloud", "slack", "adobe",
                "github", "notion", "figma", "zoom", "subscription", "saas", "license", "software",
                "openai", "microsoft 365");
        // Supplies
        put("Supplies", "office depot", "staples", "supplies", "stationery", "printer", "paper");
        // Utilities
        put("Utilities", "electric", "utility", "internet", "phone bill", "verizon", "at&t", "comcast");
        // Marketing
        put("Marketing", "ads", "advertising", "marketing", "facebook ads", "google ads", "linkedin ads");
    }

    private static void put(String category, String... keywords) {
        for (String k : keywords) {
            KEYWORD_TO_CATEGORY.put(k, category);
        }
    }

    public String categorize(String vendor, String description) {
        String text = ((vendor == null ? "" : vendor) + " " + (description == null ? "" : description)).toLowerCase();
        for (Map.Entry<String, String> entry : KEYWORD_TO_CATEGORY.entrySet()) {
            if (text.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "Other";
    }
}
