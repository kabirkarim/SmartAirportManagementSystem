package algorithms;

import models.Flight;

/**
 * Manual implementation of Merge Sort to sort Flight records
 * chronologically by departure time (24-hour HH:mm format).
 */
public class MergeSort {

    /**
     * Returns a new array of Flight objects sorted by departure time.
     * The original array (and underlying Linked List) is not modified.
     */
    public static Flight[] sortByDepartureTime(Flight[] flights) {
        if (flights == null) {
            return new Flight[0];
        }

        // Copy into a temporary array manually
        Flight[] sorted = new Flight[flights.length];
        for (int i = 0; i < flights.length; i++) {
            sorted[i] = flights[i];
        }

        if (sorted.length > 1) {
            mergeSort(sorted, 0, sorted.length - 1);
        }

        return sorted;
    }

    /**
     * Recursively divides the array into halves and merges the sorted halves.
     */
    private static void mergeSort(Flight[] arr, int left, int right) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;
        mergeSort(arr, left, mid);
        mergeSort(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    /**
     * Merges two sorted subarrays: arr[left..mid] and arr[mid+1..right].
     */
    private static void merge(Flight[] arr, int left, int mid, int right) {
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

        // Compare elements from both subarrays and place the earlier flight first
        while (i < leftSize && j < rightSize) {
            if (compareByDepartureTime(leftTemp[i], rightTemp[j]) <= 0) {
                arr[k] = leftTemp[i];
                i++;
            } else {
                arr[k] = rightTemp[j];
                j++;
            }
            k++;
        }

        // Copy any remaining elements from leftTemp
        while (i < leftSize) {
            arr[k] = leftTemp[i];
            i++;
            k++;
        }

        // Copy any remaining elements from rightTemp
        while (j < rightSize) {
            arr[k] = rightTemp[j];
            j++;
            k++;
        }
    }

    /**
     * Compares two flights by 24-hour departure time (HH:mm).
     */
    private static int compareByDepartureTime(Flight f1, Flight f2) {
        if (f1 == null && f2 == null) {
            return 0;
        }
        if (f1 == null) {
            return 1;
        }
        if (f2 == null) {
            return -1;
        }
        int mins1 = parseTimeToMinutes(f1.getDepartureTime());
        int mins2 = parseTimeToMinutes(f2.getDepartureTime());
        if (mins1 != -1 && mins2 != -1) {
            return Integer.compare(mins1, mins2);
        }
        return f1.getDepartureTime().compareTo(f2.getDepartureTime());
    }

    /**
     * Converts "HH:mm" into total minutes from midnight for numeric comparison.
     */
    private static int parseTimeToMinutes(String time) {
        if (time == null) {
            return -1;
        }
        String[] parts = time.trim().split(":");
        if (parts.length != 2) {
            return -1;
        }
        try {
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            return hours * 60 + minutes;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
