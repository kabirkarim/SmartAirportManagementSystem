package managers;

import algorithms.BinarySearch;
import algorithms.MergeSort;
import datastructures.CustomLinkedList;
import models.Flight;

/**
 * Manages all flight-related operations using CustomLinkedList for in-memory storage,
 * MergeSort for sorting by departure time, and BinarySearch for searching by Flight ID.
 */
public class FlightManager {

    private CustomLinkedList flightList;
    private Flight[] flightsSortedById; // Separate temporary array maintained for Binary Search

    public FlightManager() {
        this.flightList = new CustomLinkedList();
        this.flightsSortedById = new Flight[0];
    }

    /**
     * Rebuilds the separate Flight[] array sorted by Flight ID for Binary Search.
     */
    private void refreshBinarySearchArray() {
        Flight[] raw = flightList.toArray();
        this.flightsSortedById = BinarySearch.sortByFlightId(raw);
    }

    /**
     * Adds a new flight after validating all fields and checking for duplicate Flight IDs.
     */
    public boolean addFlight(int flightId, String flightNumber, String destination,
                             String departureTime, String flightStatus, int totalSeats) {
        return addFlight(new Flight(flightId, flightNumber, destination, departureTime, flightStatus, totalSeats));
    }

    /**
     * Adds an existing Flight object (used both by user input and file loading).
     */
    public boolean addFlight(Flight flight) {
        if (!isValidFlight(flight)) {
            return false;
        }

        // Prevent duplicate Flight IDs using Binary Search on the ID-sorted array
        if (searchFlightById(flight.getFlightId()) != null) {
            System.out.println("Error: A flight with ID " + flight.getFlightId() + " already exists.");
            return false;
        }

        flightList.insertFlight(flight);
        refreshBinarySearchArray();
        System.out.println("Flight added successfully: " + flight);
        return true;
    }

    /**
     * Loads flights into the linked list (e.g., from flights.txt) silently without duplicate errors.
     */
    public void loadFlightSilently(Flight flight) {
        if (flight == null || !isValidFlightSilent(flight)) {
            return;
        }
        if (flightList.searchById(flight.getFlightId()) == null) {
            flightList.insertFlight(flight);
            refreshBinarySearchArray();
        }
    }

    /**
     * Updates an existing flight while preserving currently booked seat counts.
     */
    public boolean updateFlight(int flightId, String newFlightNumber, String newDestination,
                                String newDepartureTime, String newStatus, int newTotalSeats) {
        Flight existing = searchFlightById(flightId);
        if (existing == null) {
            System.out.println("Error: Flight with ID " + flightId + " not found.");
            return false;
        }

        int bookedSeats = existing.getTotalSeats() - existing.getAvailableSeats();
        if (newTotalSeats < bookedSeats) {
            System.out.println("Error: Total seats (" + newTotalSeats
                    + ") cannot be less than already booked seats (" + bookedSeats + ").");
            return false;
        }

        int newAvailableSeats = newTotalSeats - bookedSeats;
        Flight updated = new Flight(flightId, newFlightNumber, newDestination,
                newDepartureTime, newStatus, newTotalSeats, newAvailableSeats);

        if (!isValidFlight(updated)) {
            return false;
        }

        boolean success = flightList.updateFlight(updated);
        if (success) {
            refreshBinarySearchArray();
            System.out.println("Flight updated successfully: " + searchFlightById(flightId));
        }
        return success;
    }

    /**
     * Deletes a flight by its unique Flight ID.
     */
    public boolean deleteFlight(int flightId) {
        boolean deleted = flightList.deleteFlight(flightId);
        if (deleted) {
            refreshBinarySearchArray();
            System.out.println("Flight ID " + flightId + " deleted successfully.");
        } else {
            System.out.println("Error: Flight ID " + flightId + " not found.");
        }
        return deleted;
    }

    /**
     * Displays all flights currently stored in the Singly Linked List.
     */
    public void viewAllFlights() {
        System.out.println("--- All Flights (Singly Linked List Order) ---");
        flightList.displayFlights();
    }

    /**
     * Extracts flights into a temporary array, sorts them by departure time
     * using Merge Sort, and displays the sorted schedule without modifying the Linked List.
     */
    public Flight[] sortFlightsByDepartureTime() {
        Flight[] snapshot = flightList.toArray();
        Flight[] sortedByTime = MergeSort.sortByDepartureTime(snapshot);

        System.out.println("--- Flights Sorted by Departure Time (Merge Sort) ---");
        if (sortedByTime.length == 0) {
            System.out.println("No flights available to sort.");
        } else {
            for (int i = 0; i < sortedByTime.length; i++) {
                System.out.println(sortedByTime[i]);
            }
        }
        return sortedByTime;
    }

    /**
     * Searches for a flight by Flight ID using Binary Search on the separate ID-sorted array.
     */
    public Flight searchFlightById(int flightId) {
        return BinarySearch.searchByFlightId(flightsSortedById, flightId);
    }

    /**
     * Searches for a flight by ID using Binary Search and prints the result.
     */
    public void displayFlightSearchById(int flightId) {
        Flight found = searchFlightById(flightId);
        if (found != null) {
            System.out.println("Flight Found (Binary Search): " + found);
        } else {
            System.out.println("Flight with ID " + flightId + " was not found.");
        }
    }

    /**
     * Updates only the flight status of an existing flight.
     */
    public boolean updateFlightStatus(int flightId, String newStatus) {
        if (!isValidText(newStatus)) {
            System.out.println("Error: Flight status cannot be empty or contain '|'.");
            return false;
        }
        Flight flight = searchFlightById(flightId);
        if (flight == null) {
            System.out.println("Error: Flight ID " + flightId + " not found.");
            return false;
        }
        flight.setFlightStatus(newStatus.trim());
        System.out.println("Flight " + flightId + " status updated to: " + flight.getFlightStatus());
        return true;
    }

    /**
     * Displays available seats for a specific flight ID.
     */
    public void viewAvailableSeats(int flightId) {
        Flight flight = searchFlightById(flightId);
        if (flight == null) {
            System.out.println("Error: Flight ID " + flightId + " not found.");
            return;
        }
        System.out.println("Flight " + flight.getFlightNumber() + " (ID: " + flight.getFlightId()
                + ", To: " + flight.getDestination() + ") -> Available Seats: "
                + flight.getAvailableSeats() + " / " + flight.getTotalSeats());
    }

    /**
     * Displays available seats for all flights.
     */
    public void viewAllAvailableSeats() {
        Flight[] flights = flightList.toArray();
        if (flights.length == 0) {
            System.out.println("No flights available.");
            return;
        }
        System.out.println("--- Available Seats Summary ---");
        for (int i = 0; i < flights.length; i++) {
            Flight f = flights[i];
            System.out.println("Flight ID: " + f.getFlightId()
                    + " | Number: " + f.getFlightNumber()
                    + " | Destination: " + f.getDestination()
                    + " | Available: " + f.getAvailableSeats() + "/" + f.getTotalSeats());
        }
    }

    /**
     * Decrements available seats by 1 when a seat is booked.
     */
    public boolean reserveSeat(int flightId) {
        Flight flight = searchFlightById(flightId);
        if (flight == null || flight.getAvailableSeats() <= 0) {
            return false;
        }
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        return true;
    }

    /**
     * Increments available seats by 1 when a ticket is cancelled.
     */
    public boolean releaseSeat(int flightId) {
        Flight flight = searchFlightById(flightId);
        if (flight == null || flight.getAvailableSeats() >= flight.getTotalSeats()) {
            return false;
        }
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        return true;
    }

    public Flight[] getAllFlights() {
        return flightList.toArray();
    }

    public int getTotalFlights() {
        return flightList.size();
    }

    public int getTotalAvailableSeats() {
        Flight[] flights = flightList.toArray();
        int total = 0;
        for (int i = 0; i < flights.length; i++) {
            total += flights[i].getAvailableSeats();
        }
        return total;
    }

    // --- Validation Helpers ---

    private boolean isValidFlight(Flight flight) {
        if (flight == null) {
            System.out.println("Error: Flight cannot be null.");
            return false;
        }
        if (flight.getFlightId() <= 0) {
            System.out.println("Error: Flight ID must be a positive integer.");
            return false;
        }
        if (!isValidText(flight.getFlightNumber())) {
            System.out.println("Error: Flight number cannot be empty or contain '|'.");
            return false;
        }
        if (!isValidText(flight.getDestination())) {
            System.out.println("Error: Destination cannot be empty or contain '|'.");
            return false;
        }
        if (!isValidTimeFormat(flight.getDepartureTime())) {
            System.out.println("Error: Departure time must be in 24-hour HH:mm format (e.g., 09:00 or 14:30).");
            return false;
        }
        if (!isValidText(flight.getFlightStatus())) {
            System.out.println("Error: Flight status cannot be empty or contain '|'.");
            return false;
        }
        if (flight.getTotalSeats() <= 0) {
            System.out.println("Error: Total seats must be greater than 0.");
            return false;
        }
        if (flight.getAvailableSeats() < 0 || flight.getAvailableSeats() > flight.getTotalSeats()) {
            System.out.println("Error: Available seats must be between 0 and " + flight.getTotalSeats() + ".");
            return false;
        }
        return true;
    }

    private boolean isValidFlightSilent(Flight flight) {
        return flight.getFlightId() > 0
                && isValidText(flight.getFlightNumber())
                && isValidText(flight.getDestination())
                && isValidTimeFormat(flight.getDepartureTime())
                && isValidText(flight.getFlightStatus())
                && flight.getTotalSeats() > 0
                && flight.getAvailableSeats() >= 0
                && flight.getAvailableSeats() <= flight.getTotalSeats();
    }

    private boolean isValidText(String value) {
        return value != null && !value.trim().isEmpty() && !value.contains("|");
    }

    private boolean isValidTimeFormat(String time) {
        if (time == null) {
            return false;
        }
        String trimmed = time.trim();
        String[] parts = trimmed.split(":");
        if (parts.length != 2 || parts[0].length() != 2 || parts[1].length() != 2) {
            return false;
        }
        try {
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
