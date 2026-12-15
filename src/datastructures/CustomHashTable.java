package datastructures;

import models.Passenger;

/**
 * Hash Table using Separate Chaining to store and retrieve Passenger records
 * keyed by their unique Passenger ID.
 */
public class CustomHashTable {

    private static class HashNode {
        int key;
        Passenger value;
        HashNode next;

        HashNode(int key, Passenger value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private static final int DEFAULT_CAPACITY = 11;

    private HashNode[] buckets;
    private int capacity;
    private int size;

    public CustomHashTable() {
        this(DEFAULT_CAPACITY);
    }

    public CustomHashTable(int capacity) {
        this.capacity = (capacity > 0) ? capacity : DEFAULT_CAPACITY;
        this.buckets = new HashNode[this.capacity];
        this.size = 0;
    }

    /**
     * Computes the bucket index for a given Passenger ID.
     * Time Complexity: O(1)
     */
    private int hash(int passengerId) {
        int index = passengerId % capacity;
        if (index < 0) {
            index += capacity;
        }
        return index;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Inserts a new passenger into the hash table.
     * Returns false if the passenger is null or the Passenger ID already exists.
     * Time Complexity: Average O(1), Worst O(n)
     */
    public boolean insert(Passenger passenger) {
        if (passenger == null) {
            return false;
        }
        int key = passenger.getPassengerId();
        int index = hash(key);

        // Check for duplicate Passenger ID in the bucket chain
        HashNode current = buckets[index];
        while (current != null) {
            if (current.key == key) {
                return false;
            }
            current = current.next;
        }

        // Insert new node at the head of the bucket chain (Separate Chaining)
        HashNode newNode = new HashNode(key, passenger);
        newNode.next = buckets[index];
        buckets[index] = newNode;
        size++;
        return true;
    }

    /**
     * Retrieves a passenger directly by Passenger ID (Hash Table Lookup).
     * Time Complexity: Average O(1), Worst O(n)
     */
    public Passenger searchById(int passengerId) {
        int index = hash(passengerId);
        HashNode current = buckets[index];
        while (current != null) {
            if (current.key == passengerId) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Updates an existing passenger's details matched by Passenger ID.
     * Time Complexity: Average O(1), Worst O(n)
     */
    public boolean update(Passenger updatedPassenger) {
        if (updatedPassenger == null) {
            return false;
        }
        int key = updatedPassenger.getPassengerId();
        int index = hash(key);
        HashNode current = buckets[index];
        while (current != null) {
            if (current.key == key) {
                current.value.setPassengerName(updatedPassenger.getPassengerName());
                current.value.setContactNumber(updatedPassenger.getContactNumber());
                current.value.setEmail(updatedPassenger.getEmail());
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Deletes a passenger record using their Passenger ID.
     * Time Complexity: Average O(1), Worst O(n)
     */
    public boolean delete(int passengerId) {
        int index = hash(passengerId);
        HashNode current = buckets[index];
        HashNode prev = null;

        while (current != null) {
            if (current.key == passengerId) {
                if (prev == null) {
                    buckets[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    /**
     * Displays all registered passengers stored across all buckets.
     * Time Complexity: O(capacity + n)
     */
    public void displayAll() {
        if (isEmpty()) {
            System.out.println("No passengers registered.");
            return;
        }
        for (int i = 0; i < capacity; i++) {
            HashNode current = buckets[i];
            while (current != null) {
                System.out.println(current.value);
                current = current.next;
            }
        }
    }

    /**
     * Displays the internal bucket structure to show Separate Chaining collisions.
     * Time Complexity: O(capacity + n)
     */
    public void displayBuckets() {
        for (int i = 0; i < capacity; i++) {
            System.out.print("Bucket " + i + ": ");
            HashNode current = buckets[i];
            if (current == null) {
                System.out.println("empty");
            } else {
                while (current != null) {
                    System.out.print("[" + current.key + ": " + current.value.getPassengerName() + "] -> ");
                    current = current.next;
                }
                System.out.println("null");
            }
        }
    }

    /**
     * Extracts all passengers into a temporary array without modifying the hash table.
     * Time Complexity: O(capacity + n)
     */
    public Passenger[] toArray() {
        Passenger[] result = new Passenger[size];
        int idx = 0;
        for (int i = 0; i < capacity; i++) {
            HashNode current = buckets[i];
            while (current != null) {
                result[idx++] = current.value;
                current = current.next;
            }
        }
        return result;
    }
}
