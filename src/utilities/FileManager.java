package utilities;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import managers.BookingManager;
import managers.FlightManager;
import managers.PassengerManager;
import models.BookingRequest;
import models.Flight;
import models.Passenger;
import models.Ticket;

/**
 * Handles permanent text-file storage and retrieval for flights, passengers,
 * tickets, and booking requests using BufferedReader and BufferedWriter.
 */
public class FileManager {

    private static final String DEFAULT_DATA_DIR = "data";

    private final String dataDir;
    private final String flightsFile;
    private final String passengersFile;
    private final String ticketsFile;
    private final String bookingsFile;

    public FileManager() {
        this(DEFAULT_DATA_DIR);
    }

    public FileManager(String dataDir) {
        this.dataDir = (dataDir == null || dataDir.trim().isEmpty()) ? DEFAULT_DATA_DIR : dataDir.trim();
        this.flightsFile = this.dataDir + File.separator + "flights.txt";
        this.passengersFile = this.dataDir + File.separator + "passengers.txt";
        this.ticketsFile = this.dataDir + File.separator + "tickets.txt";
        this.bookingsFile = this.dataDir + File.separator + "bookings.txt";
        ensureDataFilesExist();
    }

    /**
     * Ensures the data directory and all four .txt files exist so missing files never crash the app.
     */
    private void ensureDataFilesExist() {
        File dir = new File(dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        createFileIfMissing(flightsFile);
        createFileIfMissing(passengersFile);
        createFileIfMissing(ticketsFile);
        createFileIfMissing(bookingsFile);
    }

    private void createFileIfMissing(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Warning: Could not create file " + filePath + " (" + e.getMessage() + ")");
            }
        }
    }

    /**
     * Loads all records in dependency order: Flights -> Passengers -> Tickets -> Bookings.
     */
    public void loadAllData(FlightManager flightManager,
                            PassengerManager passengerManager,
                            BookingManager bookingManager) {
        loadFlights(flightManager);
        loadPassengers(passengerManager);
        loadTickets(bookingManager);
        loadBookings(bookingManager);
    }

    /**
     * Saves all in-memory records across all four files.
     */
    public void saveAllData(FlightManager flightManager,
                            PassengerManager passengerManager,
                            BookingManager bookingManager) {
        saveFlights(flightManager);
        savePassengers(passengerManager);
        saveTickets(bookingManager);
        saveBookings(bookingManager);
    }

    // =========================================================================
    // 1. FLIGHTS (flights.txt)
    // Format: flightId|flightNumber|destination|departureTime|flightStatus|totalSeats|availableSeats
    // =========================================================================

    public void loadFlights(FlightManager flightManager) {
        File file = new File(flightsFile);
        if (!file.exists()) {
            System.out.println("Info: flights.txt not found. Starting with an empty flight list.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                if (parts.length != 7) {
                    System.out.println("Warning [flights.txt line " + lineNumber + "]: Invalid column count, skipping.");
                    continue;
                }
                try {
                    int flightId = Integer.parseInt(parts[0].trim());
                    String flightNumber = parts[1].trim();
                    String destination = parts[2].trim();
                    String departureTime = parts[3].trim();
                    String flightStatus = parts[4].trim();
                    int totalSeats = Integer.parseInt(parts[5].trim());
                    int availableSeats = Integer.parseInt(parts[6].trim());

                    Flight flight = new Flight(flightId, flightNumber, destination,
                            departureTime, flightStatus, totalSeats, availableSeats);
                    flightManager.loadFlightSilently(flight);
                } catch (NumberFormatException e) {
                    System.out.println("Warning [flights.txt line " + lineNumber + "]: Invalid number format, skipping.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading flights.txt: " + e.getMessage());
        }
    }

    public boolean saveFlights(FlightManager flightManager) {
        Flight[] flights = flightManager.getAllFlights();
        String[] lines = new String[flights.length];
        for (int i = 0; i < flights.length; i++) {
            lines[i] = flights[i].toFileString();
        }
        return writeLinesSafely(flightsFile, lines);
    }

    // =========================================================================
    // 2. PASSENGERS (passengers.txt)
    // Format: passengerId|passengerName|contactNumber|email
    // =========================================================================

    public void loadPassengers(PassengerManager passengerManager) {
        File file = new File(passengersFile);
        if (!file.exists()) {
            System.out.println("Info: passengers.txt not found. Starting with an empty passenger table.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                if (parts.length != 4) {
                    System.out.println("Warning [passengers.txt line " + lineNumber + "]: Invalid column count, skipping.");
                    continue;
                }
                try {
                    int passengerId = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String contact = parts[2].trim();
                    String email = parts[3].trim();

                    Passenger passenger = new Passenger(passengerId, name, contact, email);
                    passengerManager.loadPassengerSilently(passenger);
                } catch (NumberFormatException e) {
                    System.out.println("Warning [passengers.txt line " + lineNumber + "]: Invalid Passenger ID, skipping.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading passengers.txt: " + e.getMessage());
        }
    }

    public boolean savePassengers(PassengerManager passengerManager) {
        Passenger[] passengers = passengerManager.getAllPassengers();
        String[] lines = new String[passengers.length];
        for (int i = 0; i < passengers.length; i++) {
            lines[i] = passengers[i].toFileString();
        }
        return writeLinesSafely(passengersFile, lines);
    }

    // =========================================================================
    // 3. TICKETS (tickets.txt)
    // Format: ticketId|passengerId|flightId|seatNumber|ticketPrice|ticketStatus
    // =========================================================================

    public void loadTickets(BookingManager bookingManager) {
        File file = new File(ticketsFile);
        if (!file.exists()) {
            System.out.println("Info: tickets.txt not found. Starting with no tickets.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                if (parts.length != 6) {
                    System.out.println("Warning [tickets.txt line " + lineNumber + "]: Invalid column count, skipping.");
                    continue;
                }
                try {
                    int ticketId = Integer.parseInt(parts[0].trim());
                    int passengerId = Integer.parseInt(parts[1].trim());
                    int flightId = Integer.parseInt(parts[2].trim());
                    String seatNumber = parts[3].trim();
                    double price = Double.parseDouble(parts[4].trim());
                    String status = parts[5].trim();

                    if (ticketId <= 0 || passengerId <= 0 || flightId <= 0 || price <= 0
                            || seatNumber.isEmpty() || status.isEmpty()) {
                        System.out.println("Warning [tickets.txt line " + lineNumber + "]: Invalid field value, skipping.");
                        continue;
                    }

                    Ticket ticket = new Ticket(ticketId, passengerId, flightId, seatNumber, price, status);
                    bookingManager.loadTicketSilently(ticket);
                } catch (NumberFormatException e) {
                    System.out.println("Warning [tickets.txt line " + lineNumber + "]: Invalid number format, skipping.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading tickets.txt: " + e.getMessage());
        }
    }

    public boolean saveTickets(BookingManager bookingManager) {
        Ticket[] tickets = bookingManager.getAllTickets();
        String[] lines = new String[tickets.length];
        for (int i = 0; i < tickets.length; i++) {
            lines[i] = tickets[i].toFileString();
        }
        return writeLinesSafely(ticketsFile, lines);
    }

    // =========================================================================
    // 4. BOOKING REQUESTS (bookings.txt)
    // Format: requestId|passengerId|flightId|requestInfo|requestStatus
    // =========================================================================

    public void loadBookings(BookingManager bookingManager) {
        File file = new File(bookingsFile);
        if (!file.exists()) {
            System.out.println("Info: bookings.txt not found. Starting with an empty booking queue.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                if (parts.length != 5) {
                    System.out.println("Warning [bookings.txt line " + lineNumber + "]: Invalid column count, skipping.");
                    continue;
                }
                try {
                    int requestId = Integer.parseInt(parts[0].trim());
                    int passengerId = Integer.parseInt(parts[1].trim());
                    int flightId = Integer.parseInt(parts[2].trim());
                    String info = parts[3].trim();
                    String status = parts[4].trim();

                    if (requestId <= 0 || passengerId <= 0 || flightId <= 0
                            || info.isEmpty() || status.isEmpty()) {
                        System.out.println("Warning [bookings.txt line " + lineNumber + "]: Invalid field value, skipping.");
                        continue;
                    }

                    BookingRequest request = new BookingRequest(requestId, passengerId, flightId, info, status);
                    bookingManager.loadBookingRequestSilently(request);
                } catch (NumberFormatException e) {
                    System.out.println("Warning [bookings.txt line " + lineNumber + "]: Invalid number format, skipping.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading bookings.txt: " + e.getMessage());
        }
    }

    public boolean saveBookings(BookingManager bookingManager) {
        BookingRequest[] requests = bookingManager.getAllBookingRequestsForFile();
        String[] lines = new String[requests.length];
        for (int i = 0; i < requests.length; i++) {
            lines[i] = requests[i].toFileString();
        }
        return writeLinesSafely(bookingsFile, lines);
    }

    /**
     * Writes lines to a temporary file first and replaces the target file atomically
     * so existing data is never lost if an I/O interruption occurs mid-write.
     */
    private boolean writeLinesSafely(String targetPath, String[] lines) {
        File targetFile = new File(targetPath);
        File tempFile = new File(targetPath + ".tmp");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            for (int i = 0; i < lines.length; i++) {
                writer.write(lines[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing temporary file for " + targetPath + ": " + e.getMessage());
            return false;
        }

        try {
            Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.out.println("Error replacing file " + targetPath + ": " + e.getMessage());
            return false;
        }
    }
}
