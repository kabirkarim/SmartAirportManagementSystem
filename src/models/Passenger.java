package models;

/**
 * Represents a registered passenger in the Smart Airport Management System.
 */
public class Passenger {
    private int passengerId;
    private String passengerName;
    private String contactNumber;
    private String email; // Optional

    /**
     * Creates a passenger without an email address (sets email to "N/A").
     */
    public Passenger(int passengerId, String passengerName, String contactNumber) {
        this(passengerId, passengerName, contactNumber, "N/A");
    }

    /**
     * Creates a passenger with all details.
     */
    public Passenger(int passengerId, String passengerName, String contactNumber, String email) {
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.contactNumber = contactNumber;
        if (email == null || email.trim().isEmpty()) {
            this.email = "N/A";
        } else {
            this.email = email.trim();
        }
    }

    public int getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(int passengerId) {
        this.passengerId = passengerId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            this.email = "N/A";
        } else {
            this.email = email.trim();
        }
    }

    /**
     * Converts this passenger record into a pipe-delimited string for passengers.txt.
     */
    public String toFileString() {
        return passengerId + "|" + passengerName + "|" + contactNumber + "|" + email;
    }

    @Override
    public String toString() {
        return "Passenger [ID=" + passengerId
                + ", Name=" + passengerName
                + ", Contact=" + contactNumber
                + ", Email=" + email + "]";
    }
}
