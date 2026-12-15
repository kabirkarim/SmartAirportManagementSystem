package models;

/**
 * Represents a flight in the Smart Airport Management System.
 */
public class Flight {
    private int flightId;
    private String flightNumber;
    private String destination;
    private String departureTime; // 24-hour format: HH:mm (e.g., "14:30")
    private String flightStatus;  // e.g., "Scheduled", "On Time", "Delayed", "Boarding", "Cancelled"
    private int totalSeats;
    private int availableSeats;

    /**
     * Creates a new flight where all seats are initially available.
     */
    public Flight(int flightId, String flightNumber, String destination,
                  String departureTime, String flightStatus, int totalSeats) {
        this(flightId, flightNumber, destination, departureTime, flightStatus, totalSeats, totalSeats);
    }

    /**
     * Creates a flight with an explicit available seat count (useful when loading from file).
     */
    public Flight(int flightId, String flightNumber, String destination,
                  String departureTime, String flightStatus, int totalSeats, int availableSeats) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.destination = destination;
        this.departureTime = departureTime;
        this.flightStatus = flightStatus;
        this.totalSeats = Math.max(0, totalSeats);
        if (availableSeats < 0) {
            this.availableSeats = 0;
        } else if (availableSeats > this.totalSeats) {
            this.availableSeats = this.totalSeats;
        } else {
            this.availableSeats = availableSeats;
        }
    }

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getFlightStatus() {
        return flightStatus;
    }

    public void setFlightStatus(String flightStatus) {
        this.flightStatus = flightStatus;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        if (totalSeats >= 0) {
            this.totalSeats = totalSeats;
            if (this.availableSeats > this.totalSeats) {
                this.availableSeats = this.totalSeats;
            }
        }
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        if (availableSeats < 0) {
            this.availableSeats = 0;
        } else if (availableSeats > this.totalSeats) {
            this.availableSeats = this.totalSeats;
        } else {
            this.availableSeats = availableSeats;
        }
    }

    /**
     * Converts this flight record into a pipe-delimited string for flights.txt.
     */
    public String toFileString() {
        return flightId + "|" + flightNumber + "|" + destination + "|"
                + departureTime + "|" + flightStatus + "|" + totalSeats + "|" + availableSeats;
    }

    @Override
    public String toString() {
        return "Flight [ID=" + flightId
                + ", Number=" + flightNumber
                + ", Destination=" + destination
                + ", Departure=" + departureTime
                + ", Status=" + flightStatus
                + ", Seats=" + availableSeats + "/" + totalSeats + "]";
    }
}
