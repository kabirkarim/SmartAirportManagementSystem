package algorithms;

import models.Flight;

/**
 * Manual implementation of Binary Search to find a Flight by its unique Flight ID.
 * Note: MergeSort sorts flights by departure time, so this class includes a helper
 * to prepare a separate temporary array sorted by Flight ID before Binary Search.
 */
public class BinarySearch {

    /**
     * Prepares and returns a separate temporary array of Flight objects
     * sorted in ascending order by Flight ID (using manual Merge Sort).
     * Does not modify the input array or the Linked List.
     * Time Complexity: O(n log n)
     */
    public static Flight[] sortByFlightId(Flight[] flights) {
        if (flights == null) {
            return new Flight[0];
        }

        Flight[] sorted = new Flight[flights.length];
        for (int i = 0; i < flights.length; i++) {
            sorted[i] = flights[i];
        }

        if (sorted.length > 1) {
            mergeSortById(sorted, 0, sorted.length - 1);
        }
        return sorted;
    }

    /**
     * Performs manual Binary Search on an array of Flight objects already sorted by Flight ID.
     * Returns the matching Flight object, or null if no flight has the target Flight ID.
     * Time Complexity: Best O(1), Average O(log n), Worst O(log n)
     */
    public static Flight searchByFlightId(Flight[] sortedFlights, int targetFlightId) {
        if (sortedFlights == null || sortedFlights.length == 0) {
            return null;
        }

        int low = 0;
        int high = sortedFlights.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Flight midFlight = sortedFlights[mid];

            if (midFlight == null) {
                return null;
            }

            int midId = midFlight.getFlightId();
            if (midId == targetFlightId) {
                return midFlight;
            } else if (midId < targetFlightId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return null;
    }

    /**
     * Convenience method: prepares a separate temporary array sorted by Flight ID
     * and then executes Binary Search on it.
     */
    public static Flight prepareAndSearch(Flight[] flights, int targetFlightId) {
        Flight[] sortedById = sortByFlightId(flights);
        return searchByFlightId(sortedById, targetFlightId);
    }

    private static void mergeSortById(Flight[] arr, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSortById(arr, left, mid);
        mergeSortById(arr, mid + 1, right);
        mergeById(arr, left, mid, right);
    }

    private static void mergeById(Flight[] arr, int left, int mid, int right) {
        int leftSize = mid - left + 1;
        int rightSize = right - mid;

        Flight[] leftTemp = new Flight[leftSize];
        Flight[] rightTemp = new Flight[rightSize];

        for (int i = 0; i < leftSize; i++) {
            leftTemp[i] = arr[left + i];
        }
        for (int j = 0; j < rightSize; j++) {
            rightTemp[j] = arr[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {
            if (leftTemp[i].getFlightId() <= rightTemp[j].getFlightId()) {
                arr[k++] = leftTemp[i++];
            } else {
                arr[k++] = rightTemp[j++];
            }
        }

        while (i < leftSize) {
            arr[k++] = leftTemp[i++];
        }
        while (j < rightSize) {
            arr[k++] = rightTemp[j++];
        }
    }
}
