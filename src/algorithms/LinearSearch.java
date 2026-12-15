package algorithms;

import models.Passenger;

/**
 * Manual implementation of Linear Search to find Passenger records by name.
 * Supports full-name, first-name, and partial-name case-insensitive matching.
 */
public class LinearSearch {

    /**
     * Searches an array of Passenger objects sequentially for names matching
     * the given query (case-insensitive substring match).
     * Returns an array containing all matching passengers (empty array if none found).
     * Time Complexity: O(n)
     */
    public static Passenger[] searchByName(Passenger[] passengers, String nameQuery) {
        if (passengers == null || nameQuery == null || nameQuery.trim().isEmpty()) {
            return new Passenger[0];
        }

        String normalizedQuery = nameQuery.trim().toLowerCase();

        // First pass: count matching passengers to allocate exact-sized result array
        int matchCount = 0;
        for (int i = 0; i < passengers.length; i++) {
            if (passengers[i] != null && matchesName(passengers[i], normalizedQuery)) {
                matchCount++;
            }
        }

        if (matchCount == 0) {
            return new Passenger[0];
        }

        // Second pass: collect all matching passengers
        Passenger[] matches = new Passenger[matchCount];
        int index = 0;
        for (int i = 0; i < passengers.length; i++) {
            if (passengers[i] != null && matchesName(passengers[i], normalizedQuery)) {
                matches[index++] = passengers[i];
            }
        }

        return matches;
    }

    /**
     * Checks whether a passenger's name contains the normalized query string.
     */
    private static boolean matchesName(Passenger passenger, String normalizedQuery) {
        String name = passenger.getPassengerName();
        if (name == null) {
            return false;
        }
        return name.toLowerCase().contains(normalizedQuery);
    }

    /**
     * Helper method to search and display all matching passengers on the console.
     */
    public static void searchAndDisplay(Passenger[] passengers, String nameQuery) {
        Passenger[] matches = searchByName(passengers, nameQuery);
        if (matches.length == 0) {
            System.out.println("No passengers found matching \"" + nameQuery + "\".");
            return;
        }
        System.out.println("Matching Passengers Found (" + matches.length + "):");
        for (int i = 0; i < matches.length; i++) {
            System.out.println("  " + matches[i]);
        }
    }
}
