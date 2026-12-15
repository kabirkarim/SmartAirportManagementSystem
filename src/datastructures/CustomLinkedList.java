package datastructures;

import models.Flight;

/**
 * Singly Linked List for managing Flight records dynamically.
 */
public class CustomLinkedList {

    private static class Node {
        Flight data;
        Node next;

        Node(Flight data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public CustomLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Checks whether the linked list contains no flights.
     * Time Complexity: O(1)
     */
    public boolean isEmpty() {
        return head == null;
    }

    /**
     * Returns the number of flights currently in the list.
     * Time Complexity: O(1)
     */
    public int size() {
        return size;
    }

    /**
     * Default insert operation: appends the flight at the end of the list.
     * Time Complexity: O(1)
     */
    public void insertFlight(Flight flight) {
        insertAtEnd(flight);
    }

    /**
     * Inserts a new flight at the beginning of the list.
     * Time Complexity: O(1)
     */
    public void insertAtBeginning(Flight flight) {
        if (flight == null) {
            return;
        }
        Node newNode = new Node(flight);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
        size++;
    }

    /**
     * Inserts a new flight at the end of the list using the tail pointer.
     * Time Complexity: O(1)
     */
    public void insertAtEnd(Flight flight) {
        if (flight == null) {
            return;
        }
        Node newNode = new Node(flight);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    /**
     * Searches for a flight by its unique Flight ID.
     * Time Complexity: O(n)
     */
    public Flight searchById(int flightId) {
        Node current = head;
        while (current != null) {
            if (current.data.getFlightId() == flightId) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Updates an existing flight's details matched by Flight ID.
     * Time Complexity: O(n)
     */
    public boolean updateFlight(Flight updatedFlight) {
        if (updatedFlight == null) {
            return false;
        }
        Node current = head;
        while (current != null) {
            if (current.data.getFlightId() == updatedFlight.getFlightId()) {
                current.data.setFlightNumber(updatedFlight.getFlightNumber());
                current.data.setDestination(updatedFlight.getDestination());
                current.data.setDepartureTime(updatedFlight.getDepartureTime());
                current.data.setFlightStatus(updatedFlight.getFlightStatus());
                current.data.setTotalSeats(updatedFlight.getTotalSeats());
                current.data.setAvailableSeats(updatedFlight.getAvailableSeats());
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Deletes a flight node matching the given Flight ID.
     * Time Complexity: O(n)
     */
    public boolean deleteFlight(int flightId) {
        if (isEmpty()) {
            return false;
        }

        // Case 1: Deleting the head node
        if (head.data.getFlightId() == flightId) {
            head = head.next;
            if (head == null) {
                tail = null;
            }
            size--;
            return true;
        }

        // Case 2: Deleting a middle or tail node (local trailing reference for singly linked traversal)
        Node trailing = head;
        Node current = head.next;
        while (current != null) {
            if (current.data.getFlightId() == flightId) {
                trailing.next = current.next;
                if (current == tail) {
                    tail = trailing;
                }
                size--;
                return true;
            }
            trailing = current;
            current = current.next;
        }
        return false;
    }

    /**
     * Displays all flights in the list from head to tail.
     * Time Complexity: O(n)
     */
    public void displayFlights() {
        if (isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        Node current = head;
        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
    }

    /**
     * Copies all flights into a temporary array without modifying the list.
     * Time Complexity: O(n)
     */
    public Flight[] toArray() {
        Flight[] result = new Flight[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            result[index++] = current.data;
            current = current.next;
        }
        return result;
    }
}
