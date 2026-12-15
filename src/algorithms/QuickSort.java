package algorithms;

import models.Ticket;

/**
 * Manual implementation of Quick Sort to sort Ticket records
 * in ascending order by ticket price.
 */
public class QuickSort {

    /**
     * Returns a new array of Ticket objects sorted by ticket price (low to high).
     * The original array is not modified.
     */
    public static Ticket[] sortByPrice(Ticket[] tickets) {
        if (tickets == null) {
            return new Ticket[0];
        }

        // Copy into a temporary array manually
        Ticket[] sorted = new Ticket[tickets.length];
        for (int i = 0; i < tickets.length; i++) {
            sorted[i] = tickets[i];
        }

        if (sorted.length > 1) {
            quickSort(sorted, 0, sorted.length - 1);
        }

        return sorted;
    }

    /**
     * Recursively partitions and sorts arr[low..high].
     */
    private static void quickSort(Ticket[] arr, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high);
            quickSort(arr, low, pivotIndex - 1);
            quickSort(arr, pivotIndex + 1, high);
        }
    }

    /**
     * Uses the last element as the pivot, places smaller/equal prices to the left,
     * larger prices to the right, and returns the final pivot index.
     */
    private static int partition(Ticket[] arr, int low, int high) {
        double pivotPrice = arr[high].getTicketPrice();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (arr[j].getTicketPrice() <= pivotPrice) {
                i++;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, high);
        return i + 1;
    }

    private static void swap(Ticket[] arr, int i, int j) {
        if (i != j) {
            Ticket temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
    }
}
