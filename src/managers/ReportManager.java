package managers;

import models.Flight;

/**
 * Generates airport summary reports across FlightManager, PassengerManager, and BookingManager.
 */
public class ReportManager {

    private final FlightManager flightManager;
    private final PassengerManager passengerManager;
    private final BookingManager bookingManager;

    public ReportManager(FlightManager flightManager,
                         PassengerManager passengerManager,
                         BookingManager bookingManager) {
        this.flightManager = flightManager;
        this.passengerManager = passengerManager;
        this.bookingManager = bookingManager;
    }

    public void showTotalFlights() {
        System.out.println("Total Registered Flights: " + flightManager.getTotalFlights());
    }

    public void showTotalPassengers() {
        System.out.println("Total Registered Passengers: " + passengerManager.getTotalPassengers());
    }

    public void showTotalBookedTickets() {
        System.out.println("Total Booked Tickets: " + bookingManager.getTotalBookedTickets());
    }

    public void showAvailableSeats() {
        System.out.println("Total Available Seats Across All Flights: " + flightManager.getTotalAvailableSeats());
        flightManager.viewAllAvailableSeats();
    }

    public void showCancelledTickets() {
        System.out.println("Total Cancelled Tickets: " + bookingManager.getTotalCancelledTickets());
    }

    public void showPendingBookingRequests() {
        System.out.println("Total Pending Booking Requests: " + bookingManager.getPendingRequestCount());
        bookingManager.viewPendingRequests();
    }

    /**
     * Groups and counts flights by their status using simple manual parallel arrays
     * (no HashMap or built-in collections).
     */
    public void showFlightStatusSummary() {
        Flight[] flights = flightManager.getAllFlights();
        System.out.println("--- Flight Status Summary ---");
        if (flights.length == 0) {
            System.out.println("No flights registered.");
            return;
        }

        String[] statuses = new String[flights.length];
        int[] counts = new int[flights.length];
        int uniqueStatuses = 0;

        for (int i = 0; i < flights.length; i++) {
            String status = flights[i].getFlightStatus();
            if (status == null || status.trim().isEmpty()) {
                status = "Unknown";
            }

            int foundIndex = -1;
            for (int j = 0; j < uniqueStatuses; j++) {
                if (statuses[j].equalsIgnoreCase(status)) {
                    foundIndex = j;
                    break;
                }
            }

            if (foundIndex != -1) {
                counts[foundIndex]++;
            } else {
                statuses[uniqueStatuses] = status;
                counts[uniqueStatuses] = 1;
                uniqueStatuses++;
            }
        }

        for (int i = 0; i < uniqueStatuses; i++) {
            System.out.println(statuses[i] + ": " + counts[i] + " flight(s)");
        }
    }
}
