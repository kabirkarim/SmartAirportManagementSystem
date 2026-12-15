package models;

/**
 * Represents a flight ticket issued to a passenger.
 */
public class Ticket {
    private int ticketId;
    private int passengerId;
    private int flightId;
    private String seatNumber;
    private double ticketPrice;
    private String ticketStatus; // e.g., "BOOKED", "CANCELLED"

    /**
     * Creates a new active ticket with status defaulted to "BOOKED".
     */
    public Ticket(int ticketId, int passengerId, int flightId, String seatNumber, double ticketPrice) {
        this(ticketId, passengerId, flightId, seatNumber, ticketPrice, "BOOKED");
    }

    /**
     * Creates a ticket with an explicit status (useful when loading from file).
     */
    public Ticket(int ticketId, int passengerId, int flightId, String seatNumber,
                  double ticketPrice, String ticketStatus) {
        this.ticketId = ticketId;
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.ticketPrice = (ticketPrice >= 0) ? ticketPrice : 0.0;
        this.ticketStatus = ticketStatus;
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public int getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(int passengerId) {
        this.passengerId = passengerId;
    }

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        if (ticketPrice >= 0) {
            this.ticketPrice = ticketPrice;
        }
    }

    public String getTicketStatus() {
        return ticketStatus;
    }

    public void setTicketStatus(String ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    /**
     * Converts this ticket record into a pipe-delimited string for tickets.txt.
     */
    public String toFileString() {
        return ticketId + "|" + passengerId + "|" + flightId + "|"
                + seatNumber + "|" + ticketPrice + "|" + ticketStatus;
    }

    @Override
    public String toString() {
        return "Ticket [ID=" + ticketId
                + ", PassengerID=" + passengerId
                + ", FlightID=" + flightId
                + ", Seat=" + seatNumber
                + ", Price=" + ticketPrice
                + ", Status=" + ticketStatus + "]";
    }
}
