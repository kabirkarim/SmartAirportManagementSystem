package models;

/**
 * Represents a pending or processed ticket booking request managed by the Queue.
 */
public class BookingRequest {
    private int requestId;
    private int passengerId;
    private int flightId;
    private String requestInfo;
    private String requestStatus; // e.g., "PENDING", "PROCESSED", "REJECTED"

    /**
     * Creates a new pending booking request.
     */
    public BookingRequest(int requestId, int passengerId, int flightId, String requestInfo) {
        this(requestId, passengerId, flightId, requestInfo, "PENDING");
    }

    /**
     * Creates a booking request with an explicit status (useful when loading from file).
     */
    public BookingRequest(int requestId, int passengerId, int flightId,
                          String requestInfo, String requestStatus) {
        this.requestId = requestId;
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.requestInfo = requestInfo;
        this.requestStatus = requestStatus;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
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

    public String getRequestInfo() {
        return requestInfo;
    }

    public void setRequestInfo(String requestInfo) {
        this.requestInfo = requestInfo;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    /**
     * Converts this booking request into a pipe-delimited string for bookings.txt.
     */
    public String toFileString() {
        return requestId + "|" + passengerId + "|" + flightId + "|"
                + requestInfo + "|" + requestStatus;
    }

    @Override
    public String toString() {
        return "BookingRequest [RequestID=" + requestId
                + ", PassengerID=" + passengerId
                + ", FlightID=" + flightId
                + ", Info=" + requestInfo
                + ", Status=" + requestStatus + "]";
    }
}
