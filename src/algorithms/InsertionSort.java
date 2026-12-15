package algorithms;

import models.Passenger;

/**
 * Manual implementation of Insertion Sort to sort Passenger records
 * alphabetically by passenger name.
 */
public class InsertionSort {

    /**
     * Returns a new array of Passenger objects sorted alphabetically by name.
     * The original array (and underlying Hash Table) is not modified.
     */
    public static Passenger[] sortByName(Passenger[] passengers) {
        if (passengers == null) {
            return new Passenger[0];
        }

        // Copy into a temporary array manually (no Arrays.copyOf)
        Passenger[] sorted = new Passenger[passengers.length];
        for (int i = 0; i < passengers.length; i++) {
            sorted[i] = passengers[i];
        }

        // Insertion Sort: build the sorted portion from index 1 to length - 1
        for (int i = 1; i < sorted.length; i++) {
            Passenger key = sorted[i];
            int j = i - 1;

            // Shift elements greater than 'key' one position to the right
            while (j >= 0 && compareByName(sorted[j], key) > 0) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = key;
        }

        return sorted;
    }

    /**
     * Compares two Passenger objects alphabetically by name (case-insensitive).
     */
    private static int compareByName(Passenger p1, Passenger p2) {
        if (p1 == null && p2 == null) {
            return 0;
        }
        if (p1 == null) {
            return 1;
        }
        if (p2 == null) {
            return -1;
        }
        return p1.getPassengerName().compareToIgnoreCase(p2.getPassengerName());
    }
}
