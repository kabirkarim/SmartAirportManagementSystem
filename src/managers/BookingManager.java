package managers;

import algorithms.QuickSort;
import datastructures.CustomQueue;
import models.BookingRequest;
import models.Flight;
import models.Passenger;
import models.Ticket;

/**
 * Manages ticket bookings, cancellations, automatic seat assignment,
 * FIFO booking request processing (CustomQueue), and ticket sorting (QuickSort).
 */
public class BookingManager {

    private static final int INITIAL_CAPACITY = 16;

    private FlightManager flightManager;
    private PassengerManager passengerManager;

    private Ticket[] tickets;
    private int ticketCount;

    private CustomQueue requestQueue; // Stores ONLY pending BookingRequest objects

    private BookingRequest[] processedRequests; // Stores PROCESSED / REJECTED requests for history & file persistence
    private int processedRequestCount;

    private int nextTicketId;
    private int nextRequestId;

    public BookingManager(FlightManager flightManager, PassengerManager passengerManager) {
        this.flightManager = flightManager;
        this.passengerManager = passengerManager;
        this.tickets = new Ticket[INITIAL_CAPACITY];
        this.ticketCount = 0;
        this.requestQueue = new CustomQueue();
        this.processedRequests = new BookingRequest[INITIAL_CAPACITY];
        this.processedRequestCount = 0;
        this.nextTicketId = 5001;
        this.nextRequestId = 9001;
    }

    /**
     * Books a ticket directly for an existing passenger on an existing flight,
     * automatically assigning an available seat and updating flight seat count.
     */
    public Ticket bookTicket(int passengerId, int flightId, double ticketPrice) {
        if (ticketPrice <= 0) {
            System.out.println("Error: Ticket price must be greater than 0.");
            return null;
        }

        Passenger passenger = passengerManager.searchPassengerById(passengerId);
        if (passenger == null) {
            System.out.println("Error: Passenger with ID " + passengerId + " does not exist.");
            return null;
        }

        Flight flight = flightManager.searchFlightById(flightId);
        if (flight == null) {
            System.out.println("Error: Flight with ID " + flightId + " does not exist.");
            return null;
        }

        if (flight.getFlightStatus() != null && flight.getFlightStatus().equalsIgnoreCase("Cancelled")) {
            System.out.println("Error: Cannot book ticket because Flight " + flight.getFlightNumber() + " is Cancelled.");
            return null;
        }

        if (flight.getAvailableSeats() <= 0) {
            System.out.println("Error: No available seats on Flight " + flight.getFlightNumber() + ".");
            return null;
        }

        String assignedSeat = assignNextAvailableSeat(flight);
        if (assignedSeat == null) {
            System.out.println("Error: No unassigned seats found on Flight " + flight.getFlightNumber() + ".");
            return null;
        }

        if (!flightManager.reserveSeat(flightId)) {
            System.out.println("Error: Could not reserve seat on Flight " + flight.getFlightNumber() + ".");
            return null;
        }

        int newTicketId = nextTicketId++;
        Ticket ticket = new Ticket(newTicketId, passengerId, flightId, assignedSeat, ticketPrice, "BOOKED");
        addTicketToStorage(ticket);

        System.out.println("Ticket booked successfully: " + ticket);
        return ticket;
    }

    /**
     * Cancels an active ticket and restores the seat back to the flight.
     */
    public boolean cancelTicket(int ticketId) {
        Ticket ticket = findTicketById(ticketId);
        if (ticket == null) {
            System.out.println("Error: Ticket with ID " + ticketId + " not found.");
            return false;
        }

        if ("CANCELLED".equalsIgnoreCase(ticket.getTicketStatus())) {
            System.out.println("Notice: Ticket ID " + ticketId + " is already cancelled.");
            return false;
        }

        ticket.setTicketStatus("CANCELLED");
        flightManager.releaseSeat(ticket.getFlightId());
        System.out.println("Ticket ID " + ticketId + " cancelled successfully. Seat "
                + ticket.getSeatNumber() + " on Flight ID " + ticket.getFlightId() + " is now available.");
        return true;
    }

    /**
     * Displays detailed information for a specific Ticket ID.
     */
    public void viewTicketDetails(int ticketId) {
        Ticket ticket = findTicketById(ticketId);
        if (ticket == null) {
            System.out.println("Ticket with ID " + ticketId + " not found.");
            return;
        }
        Passenger p = passengerManager.searchPassengerById(ticket.getPassengerId());
        Flight f = flightManager.searchFlightById(ticket.getFlightId());

        System.out.println("--- Ticket Details ---");
        System.out.println(ticket);
        if (p != null) {
            System.out.println("  Passenger: " + p.getPassengerName() + " (Contact: " + p.getContactNumber() + ")");
        }
        if (f != null) {
            System.out.println("  Flight: " + f.getFlightNumber() + " -> " + f.getDestination()
                    + " at " + f.getDepartureTime() + " (" + f.getFlightStatus() + ")");
        }
    }

    /**
     * Displays all tickets (both booked and cancelled).
     */
    public void viewAllTickets() {
        System.out.println("--- All Tickets ---");
        if (ticketCount == 0) {
            System.out.println("No tickets found.");
            return;
        }
        for (int i = 0; i < ticketCount; i++) {
            System.out.println(tickets[i]);
        }
    }

    /**
     * Checks and prints available seats for a given Flight ID.
     */
    public void checkAvailableSeats(int flightId) {
        flightManager.viewAvailableSeats(flightId);
    }

    /**
     * Updates the price of an existing active ticket.
     */
    public boolean updateTicketPrice(int ticketId, double newPrice) {
        if (newPrice <= 0) {
            System.out.println("Error: Ticket price must be greater than 0.");
            return false;
        }
        Ticket ticket = findTicketById(ticketId);
        if (ticket == null) {
            System.out.println("Error: Ticket ID " + ticketId + " not found.");
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(ticket.getTicketStatus())) {
            System.out.println("Error: Cannot update price of a cancelled ticket.");
            return false;
        }
        ticket.setTicketPrice(newPrice);
        System.out.println("Ticket " + ticketId + " price updated to: " + newPrice);
        return true;
    }

    /**
     * Validates passenger and flight existence and enqueues a new pending BookingRequest.
     */
    public BookingRequest addBookingRequest(int passengerId, int flightId, String requestInfo) {
        if (passengerManager.searchPassengerById(passengerId) == null) {
            System.out.println("Error: Passenger with ID " + passengerId + " does not exist.");
            return null;
        }
        if (flightManager.searchFlightById(flightId) == null) {
            System.out.println("Error: Flight with ID " + flightId + " does not exist.");
            return null;
        }
        if (requestInfo == null || requestInfo.trim().isEmpty() || requestInfo.contains("|")) {
            System.out.println("Error: Request info cannot be empty or contain '|'.");
            return null;
        }

        int reqId = nextRequestId++;
        BookingRequest request = new BookingRequest(reqId, passengerId, flightId, requestInfo.trim(), "PENDING");
        requestQueue.enqueue(request);
        System.out.println("Booking request added to Queue: " + request);
        return request;
    }

    /**
     * Dequeues the oldest pending BookingRequest (FIFO) and attempts to issue a Ticket.
     */
    public Ticket processNextBookingRequest(double ticketPrice) {
        if (requestQueue.isEmpty()) {
            System.out.println("No pending booking requests in the Queue.");
            return null;
        }
        if (ticketPrice <= 0) {
            System.out.println("Error: Ticket price must be greater than 0 to process a request.");
            return null;
        }

        BookingRequest request = requestQueue.dequeue();
        System.out.println("Processing Booking Request ID " + request.getRequestId()
                + " (Passenger ID: " + request.getPassengerId()
                + ", Flight ID: " + request.getFlightId() + ")...");

        Ticket issuedTicket = bookTicket(request.getPassengerId(), request.getFlightId(), ticketPrice);
        if (issuedTicket != null) {
            request.setRequestStatus("PROCESSED");
            System.out.println("Request ID " + request.getRequestId() + " processed and removed from Queue.");
        } else {
            request.setRequestStatus("REJECTED");
            System.out.println("Request ID " + request.getRequestId() + " could not be fulfilled and was marked REJECTED.");
        }

        addProcessedRequestToHistory(request);
        return issuedTicket;
    }

    /**
     * Displays all pending booking requests currently waiting in the Queue.
     */
    public void viewPendingRequests() {
        System.out.println("--- Pending Booking Requests (FIFO Queue) ---");
        requestQueue.displayPendingRequests();
    }

    /**
     * Displays the next pending request at the front of the Queue without removing it.
     */
    public void viewNextPendingRequest() {
        BookingRequest next = requestQueue.peek();
        if (next == null) {
            System.out.println("No pending booking requests in the Queue.");
        } else {
            System.out.println("Next Pending Request: " + next);
        }
    }

    /**
     * Copies tickets into a temporary array, sorts them by ticket price using Quick Sort,
     * and displays the result without altering permanent ticket storage.
     */
    public Ticket[] sortTicketsByPrice() {
        Ticket[] snapshot = getAllTickets();
        Ticket[] sorted = QuickSort.sortByPrice(snapshot);

        System.out.println("--- Tickets Sorted by Price (Quick Sort) ---");
        if (sorted.length == 0) {
            System.out.println("No tickets available to sort.");
        } else {
            for (int i = 0; i < sorted.length; i++) {
                System.out.println(sorted[i]);
            }
        }
        return sorted;
    }

    // --- File Loading & Reporting Helpers ---

    public void loadTicketSilently(Ticket ticket) {
        if (ticket == null || ticket.getTicketId() <= 0) {
            return;
        }
        if (findTicketById(ticket.getTicketId()) != null) {
            return;
        }
        addTicketToStorage(ticket);
        if (ticket.getTicketId() >= nextTicketId) {
            nextTicketId = ticket.getTicketId() + 1;
        }
    }

    public void loadBookingRequestSilently(BookingRequest request) {
        if (request == null || request.getRequestId() <= 0) {
            return;
        }
        if ("PENDING".equalsIgnoreCase(request.getRequestStatus())) {
            requestQueue.enqueue(request);
        } else {
            addProcessedRequestToHistory(request);
        }
        if (request.getRequestId() >= nextRequestId) {
            nextRequestId = request.getRequestId() + 1;
        }
    }

    public Ticket[] getAllTickets() {
        Ticket[] copy = new Ticket[ticketCount];
        for (int i = 0; i < ticketCount; i++) {
            copy[i] = tickets[i];
        }
        return copy;
    }

    public BookingRequest[] getPendingRequests() {
        return requestQueue.toArray();
    }

    public BookingRequest[] getAllBookingRequestsForFile() {
        BookingRequest[] pending = requestQueue.toArray();
        BookingRequest[] all = new BookingRequest[pending.length + processedRequestCount];
        int index = 0;
        for (int i = 0; i < pending.length; i++) {
            all[index++] = pending[i];
        }
        for (int i = 0; i < processedRequestCount; i++) {
            all[index++] = processedRequests[i];
        }
        return all;
    }

    public int getTotalBookedTickets() {
        int count = 0;
        for (int i = 0; i < ticketCount; i++) {
            if ("BOOKED".equalsIgnoreCase(tickets[i].getTicketStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getTotalCancelledTickets() {
        int count = 0;
        for (int i = 0; i < ticketCount; i++) {
            if ("CANCELLED".equalsIgnoreCase(tickets[i].getTicketStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getPendingRequestCount() {
        return requestQueue.size();
    }

    // --- Internal Seat & Array Helpers ---

    /**
     * Finds the lowest unassigned seat number ("S1", "S2", ...) for the given flight
     * by checking all active BOOKED tickets for that flight.
     */
    private String assignNextAvailableSeat(Flight flight) {
        int totalSeats = flight.getTotalSeats();
        for (int seatNum = 1; seatNum <= totalSeats; seatNum++) {
            String candidate = "S" + seatNum;
            if (!isSeatOccupied(flight.getFlightId(), candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isSeatOccupied(int flightId, String seatNumber) {
        for (int i = 0; i < ticketCount; i++) {
            Ticket t = tickets[i];
            if (t.getFlightId() == flightId
                    && "BOOKED".equalsIgnoreCase(t.getTicketStatus())
                    && seatNumber.equalsIgnoreCase(t.getSeatNumber())) {
                return true;
            }
        }
        return false;
    }

    public Ticket findTicketById(int ticketId) {
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].getTicketId() == ticketId) {
                return tickets[i];
            }
        }
        return null;
    }

    private void addTicketToStorage(Ticket ticket) {
        if (ticketCount == tickets.length) {
            Ticket[] expanded = new Ticket[tickets.length * 2];
            for (int i = 0; i < ticketCount; i++) {
                expanded[i] = tickets[i];
            }
            tickets = expanded;
        }
        tickets[ticketCount++] = ticket;
    }

    private void addProcessedRequestToHistory(BookingRequest request) {
        if (processedRequestCount == processedRequests.length) {
            BookingRequest[] expanded = new BookingRequest[processedRequests.length * 2];
            for (int i = 0; i < processedRequestCount; i++) {
                expanded[i] = processedRequests[i];
            }
            processedRequests = expanded;
        }
        processedRequests[processedRequestCount++] = request;
    }
}
