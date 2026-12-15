package utilities;

import java.util.Scanner;

/**
 * Validates console user input safely using Scanner.nextLine()
 * so invalid input never crashes the application.
 */
public class InputValidator {

    /**
     * Reads any valid integer from the console.
     */
    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads a positive integer (> 0) from the console.
     */
    public static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Invalid input. Please enter a number greater than 0.");
        }
    }

    /**
     * Reads an integer within [min, max] (used for menu selection).
     */
    public static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Invalid choice. Please enter a number between " + min + " and " + max + ".");
        }
    }

    /**
     * Reads a positive decimal value (> 0) from the console.
     */
    public static double readPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("Invalid input. Please enter an amount greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid numeric amount.");
            }
        }
    }

    /**
     * Reads a non-empty string that does not contain the file delimiter '|'.
     */
    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Invalid input. This field cannot be empty.");
            } else if (input.contains("|")) {
                System.out.println("Invalid input. The '|' character is not allowed.");
            } else {
                return input;
            }
        }
    }

    /**
     * Reads a contact number containing 7 to 15 digits (optional '+', '-', spaces).
     */
    public static String readValidContact(Scanner scanner, String prompt) {
        while (true) {
            String input = readNonEmptyString(scanner, prompt);
            int digitCount = 0;
            boolean validChars = true;
            for (int i = 0; i < input.length(); i++) {
                char ch = input.charAt(i);
                if (Character.isDigit(ch)) {
                    digitCount++;
                } else if (ch != '-' && ch != '+' && ch != ' ') {
                    validChars = false;
                    break;
                }
            }
            if (validChars && digitCount >= 7 && digitCount <= 15) {
                return input;
            }
            System.out.println("Invalid contact number. Use 7-15 digits (optional '+' or '-').");
        }
    }

    /**
     * Reads an optional email address. Pressing Enter leaves it as "N/A".
     */
    public static String readOptionalEmail(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return "N/A";
            }
            if (input.contains("|")) {
                System.out.println("Invalid input. The '|' character is not allowed.");
                continue;
            }
            int atIndex = input.indexOf('@');
            int dotIndex = input.lastIndexOf('.');
            if (atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < input.length() - 1) {
                return input;
            }
            System.out.println("Invalid email format. Enter a valid email or press Enter to skip.");
        }
    }

    /**
     * Reads a 24-hour time string in HH:mm format (00:00 to 23:59).
     */
    public static String readValidTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            String[] parts = input.split(":");
            if (parts.length == 2 && parts[0].length() == 2 && parts[1].length() == 2) {
                try {
                    int hour = Integer.parseInt(parts[0]);
                    int minute = Integer.parseInt(parts[1]);
                    if (hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59) {
                        return input;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            System.out.println("Invalid time format. Please use 24-hour HH:mm format (e.g., 09:00 or 14:30).");
        }
    }
}
