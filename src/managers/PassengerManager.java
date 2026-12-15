package managers;

import algorithms.InsertionSort;
import algorithms.LinearSearch;
import datastructures.CustomHashTable;
import models.Passenger;

/**
 * Manages passenger registration, updates, deletion, searching, and sorting
 * using CustomHashTable for storage, LinearSearch for name queries,
 * Hash Table Lookup for ID retrieval, and InsertionSort for alphabetical sorting.
 */
public class PassengerManager {

    private CustomHashTable passengerTable;

    public PassengerManager() {
        this.passengerTable = new CustomHashTable();
    }

    /**
     * Registers a passenger without an email address (defaults email to "N/A").
     */
    public boolean registerPassenger(int passengerId, String passengerName, String contactNumber) {
        return registerPassenger(new Passenger(passengerId, passengerName, contactNumber));
    }

    /**
     * Registers a passenger with all details.
     */
    public boolean registerPassenger(int passengerId, String passengerName,
                                     String contactNumber, String email) {
        return registerPassenger(new Passenger(passengerId, passengerName, contactNumber, email));
    }

    /**
     * Registers a Passenger object after validating fields and preventing duplicate IDs.
     */
    public boolean registerPassenger(Passenger passenger) {
        if (!isValidPassenger(passenger)) {
            return false;
        }

        // Prevent duplicate Passenger IDs via Hash Table Lookup
        if (passengerTable.searchById(passenger.getPassengerId()) != null) {
            System.out.println("Error: A passenger with ID " + passenger.getPassengerId() + " already exists.");
            return false;
        }

        boolean inserted = passengerTable.insert(passenger);
        if (inserted) {
            System.out.println("Passenger registered successfully: " + passenger);
        } else {
            System.out.println("Error: Failed to register passenger.");
        }
        return inserted;
    }

    /**
     * Loads a passenger silently from file into the Hash Table during startup.
     */
    public void loadPassengerSilently(Passenger passenger) {
        if (passenger == null || !isValidPassengerSilent(passenger)) {
            return;
        }
        passengerTable.insert(passenger);
    }

    /**
     * Updates an existing passenger's details matched by Passenger ID.
     */
    public boolean updatePassenger(int passengerId, String newName,
                                   String newContactNumber, String newEmail) {
        if (passengerTable.searchById(passengerId) == null) {
            System.out.println("Error: Passenger with ID " + passengerId + " not found.");
            return false;
        }

        Passenger updated = new Passenger(passengerId, newName, newContactNumber, newEmail);
        if (!isValidPassenger(updated)) {
            return false;
        }

        boolean success = passengerTable.update(updated);
        if (success) {
            System.out.println("Passenger updated successfully: " + passengerTable.searchById(passengerId));
        }
        return success;
    }

    /**
     * Deletes a passenger record using their Passenger ID.
     */
    public boolean deletePassenger(int passengerId) {
        boolean deleted = passengerTable.delete(passengerId);
        if (deleted) {
            System.out.println("Passenger ID " + passengerId + " deleted successfully.");
        } else {
            System.out.println("Error: Passenger ID " + passengerId + " not found.");
        }
        return deleted;
    }

    /**
     * Displays all registered passengers currently in the Hash Table.
     */
    public void viewAllPassengers() {
        System.out.println("--- All Registered Passengers (Hash Table) ---");
        passengerTable.displayAll();
    }

    /**
     * Displays the Hash Table buckets (useful for inspecting Separate Chaining).
     */
    public void viewHashTableBuckets() {
        System.out.println("--- Hash Table Buckets (Separate Chaining) ---");
        passengerTable.displayBuckets();
    }

    /**
     * Searches passengers by full, first, or partial name using Linear Search
     * and displays all matching passengers.
     */
    public Passenger[] searchPassengersByName(String nameQuery) {
        if (!isValidText(nameQuery)) {
            System.out.println("Error: Search name query cannot be empty.");
            return new Passenger[0];
        }

        Passenger[] snapshot = passengerTable.toArray();
        Passenger[] matches = LinearSearch.searchByName(snapshot, nameQuery);

        System.out.println("--- Linear Search Results for \"" + nameQuery.trim() + "\" ---");
        if (matches.length == 0) {
            System.out.println("No matching passengers found.");
        } else {
            System.out.println("Matching Passengers Found (" + matches.length + "):");
            for (int i = 0; i < matches.length; i++) {
                System.out.println((i + 1) + ". " + matches[i]);
            }
        }
        return matches;
    }

    /**
     * Retrieves a passenger directly by Passenger ID using Hash Table Lookup.
     */
    public Passenger searchPassengerById(int passengerId) {
        return passengerTable.searchById(passengerId);
    }

    /**
     * Searches for a passenger by ID using Hash Table Lookup and prints the result.
     */
    public void displayPassengerSearchById(int passengerId) {
        Passenger found = searchPassengerById(passengerId);
        if (found != null) {
            System.out.println("Passenger Found (Hash Table Lookup): " + found);
        } else {
            System.out.println("Passenger with ID " + passengerId + " was not found.");
        }
    }

    /**
     * Extracts passengers into a temporary array, sorts them alphabetically by name
     * using Insertion Sort, and displays them without modifying the Hash Table.
     */
    public Passenger[] sortPassengersByName() {
        Passenger[] snapshot = passengerTable.toArray();
        Passenger[] sorted = InsertionSort.sortByName(snapshot);

        System.out.println("--- Passengers Sorted Alphabetically by Name (Insertion Sort) ---");
        if (sorted.length == 0) {
            System.out.println("No passengers available to sort.");
        } else {
            for (int i = 0; i < sorted.length; i++) {
                System.out.println(sorted[i]);
            }
        }
        return sorted;
    }

    public Passenger[] getAllPassengers() {
        return passengerTable.toArray();
    }

    public int getTotalPassengers() {
        return passengerTable.size();
    }

    // --- Validation Helpers ---

    private boolean isValidPassenger(Passenger passenger) {
        if (passenger == null) {
            System.out.println("Error: Passenger cannot be null.");
            return false;
        }
        if (passenger.getPassengerId() <= 0) {
            System.out.println("Error: Passenger ID must be a positive integer.");
            return false;
        }
        if (!isValidText(passenger.getPassengerName())) {
            System.out.println("Error: Passenger name cannot be empty or contain '|'.");
            return false;
        }
        if (!isValidContact(passenger.getContactNumber())) {
            System.out.println("Error: Contact number must be 7-15 digits (optional '+' or '-').");
            return false;
        }
        if (!isValidOptionalEmail(passenger.getEmail())) {
            System.out.println("Error: Email format is invalid or contains '|'.");
            return false;
        }
        return true;
    }

    private boolean isValidPassengerSilent(Passenger passenger) {
        return passenger.getPassengerId() > 0
                && isValidText(passenger.getPassengerName())
                && isValidContact(passenger.getContactNumber())
                && isValidOptionalEmail(passenger.getEmail());
    }

    private boolean isValidText(String value) {
        return value != null && !value.trim().isEmpty() && !value.contains("|");
    }

    private boolean isValidContact(String contact) {
        if (!isValidText(contact)) {
            return false;
        }
        String cleaned = contact.trim();
        int digitCount = 0;
        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);
            if (Character.isDigit(ch)) {
                digitCount++;
            } else if (ch != '-' && ch != '+' && ch != ' ') {
                return false;
            }
        }
        return digitCount >= 7 && digitCount <= 15;
    }

    private boolean isValidOptionalEmail(String email) {
        if (email == null || email.trim().isEmpty() || email.trim().equalsIgnoreCase("N/A")) {
            return true;
        }
        String trimmed = email.trim();
        if (trimmed.contains("|")) {
            return false;
        }
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < trimmed.length() - 1;
    }
}
