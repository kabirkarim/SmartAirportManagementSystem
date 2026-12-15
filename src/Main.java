import java.util.Scanner;
import managers.BookingManager;
import managers.FlightManager;
import managers.PassengerManager;
import managers.ReportManager;
import utilities.FileManager;
import utilities.InputValidator;

/**
 * Entry point and console menu navigation for the Smart Airport Management System.
 */
public class Main {

    private static FlightManager flightManager;
    private static PassengerManager passengerManager;
    private static BookingManager bookingManager;
    private static ReportManager reportManager;
    private static FileManager fileManager;
    private static Scanner scanner;

    public static void main(String[] args) {
        flightManager = new FlightManager();
        passengerManager = new PassengerManager();
        bookingManager = new BookingManager(flightManager, passengerManager);
        reportManager = new ReportManager(flightManager, passengerManager, bookingManager);
        fileManager = new FileManager();
        scanner = new Scanner(System.in);

        // Load saved data from text files on startup
        System.out.println("Loading airport records from data files...");
        fileManager.loadAllData(flightManager, passengerManager, bookingManager);

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputValidator.readIntInRange(scanner, "Enter Your Choice: ", 1, 6);

            switch (choice) {
                case 1:
                    handleFlightManagementMenu();
                    break;
                case 2:
                    handlePassengerManagementMenu();
                    break;
                case 3:
                    handleTicketBookingMenu();
                    break;
                case 4:
                    handleSearchAndSortingMenu();
                    break;
                case 5:
                    handleReportsMenu();
                    break;
                case 6:
                    System.out.println("Saving all records before exit...");
                    fileManager.saveAllData(flightManager, passengerManager, bookingManager);
                    System.out.println("Thank you for using Smart Airport Management System. Goodbye!");
                    running = false;
                    break;
            }
        }

        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n==================================================");
        System.out.println("         SMART AIRPORT MANAGEMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println("1. Flight Management");
        System.out.println("2. Passenger Management");
        System.out.println("3. Ticket Booking Management");
        System.out.println("4. Search and Sorting");
        System.out.println("5. Reports");
        System.out.println("6. Exit");
        System.out.println("--------------------------------------------------");
    }

    // =========================================================================
    // 1. FLIGHT MANAGEMENT MENU
    // =========================================================================

    private static void handleFlightManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- FLIGHT MANAGEMENT MENU ---");
            System.out.println("1. Add Flight");
            System.out.println("2. Update Flight");
            System.out.println("3. Delete Flight");
            System.out.println("4. View All Flights");
            System.out.println("5. Sort Flights by Departure Time");
            System.out.println("6. Search Flight by ID");
            System.out.println("7. Update Flight Status");
            System.out.println("8. View Available Seats");
            System.out.println("9. Back to Main Menu");

            int choice = InputValidator.readIntInRange(scanner, "Enter Your Choice: ", 1, 9);
            switch (choice) {
                case 1: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Flight ID: ");
                    String number = InputValidator.readNonEmptyString(scanner, "Enter Flight Number (e.g., PK101): ");
                    String destination = InputValidator.readNonEmptyString(scanner, "Enter Destination: ");
                    String departure = InputValidator.readValidTime(scanner, "Enter Departure Time (HH:mm): ");
                    String status = InputValidator.readNonEmptyString(scanner, "Enter Flight Status (e.g., Scheduled, On Time): ");
                    int seats = InputValidator.readPositiveInt(scanner, "Enter Total Seats: ");
                    if (flightManager.addFlight(id, number, destination, departure, status, seats)) {
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 2: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Flight ID to update: ");
                    String number = InputValidator.readNonEmptyString(scanner, "Enter New Flight Number: ");
                    String destination = InputValidator.readNonEmptyString(scanner, "Enter New Destination: ");
                    String departure = InputValidator.readValidTime(scanner, "Enter New Departure Time (HH:mm): ");
                    String status = InputValidator.readNonEmptyString(scanner, "Enter New Flight Status: ");
                    int seats = InputValidator.readPositiveInt(scanner, "Enter New Total Seats: ");
                    if (flightManager.updateFlight(id, number, destination, departure, status, seats)) {
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 3: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Flight ID to delete: ");
                    if (flightManager.deleteFlight(id)) {
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 4:
                    flightManager.viewAllFlights();
                    break;
                case 5:
                    flightManager.sortFlightsByDepartureTime();
                    break;
                case 6: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Flight ID to search: ");
                    flightManager.displayFlightSearchById(id);
                    break;
                }
                case 7: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Flight ID: ");
                    String status = InputValidator.readNonEmptyString(scanner, "Enter New Status (e.g., On Time, Delayed, Boarding, Cancelled): ");
                    if (flightManager.updateFlightStatus(id, status)) {
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 8: {
                    int id = InputValidator.readInt(scanner, "Enter Flight ID (or 0 to view all flights): ");
                    if (id == 0) {
                        flightManager.viewAllAvailableSeats();
                    } else if (id > 0) {
                        flightManager.viewAvailableSeats(id);
                    } else {
                        System.out.println("Invalid Flight ID.");
                    }
                    break;
                }
                case 9:
                    back = true;
                    break;
            }
        }
    }

    // =========================================================================
    // 2. PASSENGER MANAGEMENT MENU
    // =========================================================================

    private static void handlePassengerManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PASSENGER MANAGEMENT MENU ---");
            System.out.println("1. Register Passenger");
            System.out.println("2. Update Passenger");
            System.out.println("3. Delete Passenger");
            System.out.println("4. View All Passengers");
            System.out.println("5. Search Passenger by Name");
            System.out.println("6. Search Passenger by ID");
            System.out.println("7. Sort Passengers by Name");
            System.out.println("8. Back to Main Menu");

            int choice = InputValidator.readIntInRange(scanner, "Enter Your Choice: ", 1, 8);
            switch (choice) {
                case 1: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Passenger ID: ");
                    String name = InputValidator.readNonEmptyString(scanner, "Enter Passenger Name: ");
                    String contact = InputValidator.readValidContact(scanner, "Enter Contact Number: ");
                    String email = InputValidator.readOptionalEmail(scanner, "Enter Email (optional, press Enter to skip): ");
                    if (passengerManager.registerPassenger(id, name, contact, email)) {
                        fileManager.savePassengers(passengerManager);
                    }
                    break;
                }
                case 2: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Passenger ID to update: ");
                    String name = InputValidator.readNonEmptyString(scanner, "Enter New Name: ");
                    String contact = InputValidator.readValidContact(scanner, "Enter New Contact Number: ");
                    String email = InputValidator.readOptionalEmail(scanner, "Enter New Email (optional, press Enter to skip): ");
                    if (passengerManager.updatePassenger(id, name, contact, email)) {
                        fileManager.savePassengers(passengerManager);
                    }
                    break;
                }
                case 3: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Passenger ID to delete: ");
                    if (passengerManager.deletePassenger(id)) {
                        fileManager.savePassengers(passengerManager);
                    }
                    break;
                }
                case 4:
                    passengerManager.viewAllPassengers();
                    break;
                case 5: {
                    String query = InputValidator.readNonEmptyString(scanner, "Enter Passenger Name (full or partial): ");
                    passengerManager.searchPassengersByName(query);
                    break;
                }
                case 6: {
                    int id = InputValidator.readPositiveInt(scanner, "Enter Passenger ID to lookup: ");
                    passengerManager.displayPassengerSearchById(id);
                    break;
                }
                case 7:
                    passengerManager.sortPassengersByName();
                    break;
                case 8:
                    back = true;
                    break;
            }
        }
    }

    // =========================================================================
    // 3. TICKET BOOKING MANAGEMENT MENU
    // =========================================================================

    private static void handleTicketBookingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- TICKET BOOKING MANAGEMENT MENU ---");
            System.out.println("1. Book Ticket");
            System.out.println("2. Cancel Ticket");
            System.out.println("3. View Ticket Details");
            System.out.println("4. Check Available Seats");
            System.out.println("5. Add Booking Request");
            System.out.println("6. Process Booking Request");
            System.out.println("7. Sort Tickets by Price");
            System.out.println("8. Back to Main Menu");

            int choice = InputValidator.readIntInRange(scanner, "Enter Your Choice: ", 1, 8);
            switch (choice) {
                case 1: {
                    int passengerId = InputValidator.readPositiveInt(scanner, "Enter Passenger ID: ");
                    int flightId = InputValidator.readPositiveInt(scanner, "Enter Flight ID: ");
                    double price = InputValidator.readPositiveDouble(scanner, "Enter Ticket Price: ");
                    if (bookingManager.bookTicket(passengerId, flightId, price) != null) {
                        fileManager.saveTickets(bookingManager);
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 2: {
                    int ticketId = InputValidator.readPositiveInt(scanner, "Enter Ticket ID to cancel: ");
                    if (bookingManager.cancelTicket(ticketId)) {
                        fileManager.saveTickets(bookingManager);
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 3: {
                    int ticketId = InputValidator.readInt(scanner, "Enter Ticket ID (or 0 to view all tickets): ");
                    if (ticketId == 0) {
                        bookingManager.viewAllTickets();
                    } else if (ticketId > 0) {
                        bookingManager.viewTicketDetails(ticketId);
                    } else {
                        System.out.println("Invalid Ticket ID.");
                    }
                    break;
                }
                case 4: {
                    int flightId = InputValidator.readPositiveInt(scanner, "Enter Flight ID: ");
                    bookingManager.checkAvailableSeats(flightId);
                    break;
                }
                case 5: {
                    int passengerId = InputValidator.readPositiveInt(scanner, "Enter Passenger ID: ");
                    int flightId = InputValidator.readPositiveInt(scanner, "Enter Flight ID: ");
                    String info = InputValidator.readNonEmptyString(scanner, "Enter Request Info (e.g., Window seat): ");
                    if (bookingManager.addBookingRequest(passengerId, flightId, info) != null) {
                        fileManager.saveBookings(bookingManager);
                    }
                    break;
                }
                case 6: {
                    bookingManager.viewNextPendingRequest();
                    if (bookingManager.getPendingRequestCount() > 0) {
                        double price = InputValidator.readPositiveDouble(scanner, "Enter Ticket Price for this request: ");
                        bookingManager.processNextBookingRequest(price);
                        fileManager.saveBookings(bookingManager);
                        fileManager.saveTickets(bookingManager);
                        fileManager.saveFlights(flightManager);
                    }
                    break;
                }
                case 7:
                    bookingManager.sortTicketsByPrice();
                    break;
                case 8:
                    back = true;
                    break;
            }
        }
    }

    // =========================================================================
    // 4. SEARCH AND SORTING MENU
    // =========================================================================

    private static void handleSearchAndSortingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- SEARCH AND SORTING MENU ---");
            System.out.println("1. Linear Search - Passenger Name");
            System.out.println("2. Binary Search - Flight ID");
            System.out.println("3. Hash Table Lookup - Passenger ID");
            System.out.println("4. Insertion Sort - Passenger Name");
            System.out.println("5. Merge Sort - Flight Departure Time");
            System.out.println("6. Quick Sort - Ticket Price");
            System.out.println("7. Back to Main Menu");

            int choice = InputValidator.readIntInRange(scanner, "Enter Your Choice: ", 1, 7);
            switch (choice) {
                case 1: {
                    String query = InputValidator.readNonEmptyString(scanner, "Enter Passenger Name (full or partial): ");
                    passengerManager.searchPassengersByName(query);
                    break;
                }
                case 2: {
                    int flightId = InputValidator.readPositiveInt(scanner, "Enter Flight ID: ");
                    flightManager.displayFlightSearchById(flightId);
                    break;
                }
                case 3: {
                    int passengerId = InputValidator.readPositiveInt(scanner, "Enter Passenger ID: ");
                    passengerManager.displayPassengerSearchById(passengerId);
                    break;
                }
                case 4:
                    passengerManager.sortPassengersByName();
                    break;
                case 5:
                    flightManager.sortFlightsByDepartureTime();
                    break;
                case 6:
                    bookingManager.sortTicketsByPrice();
                    break;
                case 7:
                    back = true;
                    break;
            }
        }
    }

    // =========================================================================
    // 5. REPORTS MENU
    // =========================================================================

    private static void handleReportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- REPORTS MENU ---");
            System.out.println("1. Total Flights");
            System.out.println("2. Total Passengers");
            System.out.println("3. Total Booked Tickets");
            System.out.println("4. Available Seats");
            System.out.println("5. Cancelled Tickets");
            System.out.println("6. Pending Booking Requests");
            System.out.println("7. Flight Status Summary");
            System.out.println("8. Back to Main Menu");

            int choice = InputValidator.readIntInRange(scanner, "Enter Your Choice: ", 1, 8);
            switch (choice) {
                case 1:
                    reportManager.showTotalFlights();
                    break;
                case 2:
                    reportManager.showTotalPassengers();
                    break;
                case 3:
                    reportManager.showTotalBookedTickets();
                    break;
                case 4:
                    reportManager.showAvailableSeats();
                    break;
                case 5:
                    reportManager.showCancelledTickets();
                    break;
                case 6:
                    reportManager.showPendingBookingRequests();
                    break;
                case 7:
                    reportManager.showFlightStatusSummary();
                    break;
                case 8:
                    back = true;
                    break;
            }
        }
    }
}
