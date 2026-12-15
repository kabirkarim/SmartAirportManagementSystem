package datastructures;

import models.BookingRequest;

/**
 * FIFO Queue implemented using custom linked nodes to manage pending booking requests.
 */
public class CustomQueue {

    private static class Node {
        BookingRequest data;
        Node next;

        Node(BookingRequest data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public CustomQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    /**
     * Checks whether the queue is empty.
     * Time Complexity: O(1)
     */
    public boolean isEmpty() {
        return front == null;
    }

    /**
     * Returns the number of pending requests in the queue.
     * Time Complexity: O(1)
     */
    public int size() {
        return size;
    }

    /**
     * Adds a booking request to the rear of the queue.
     * Time Complexity: O(1)
     */
    public void enqueue(BookingRequest request) {
        if (request == null) {
            return;
        }
        Node newNode = new Node(request);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    /**
     * Removes and returns the oldest pending booking request from the front of the queue.
     * Returns null if the queue is empty.
     * Time Complexity: O(1)
     */
    public BookingRequest dequeue() {
        if (isEmpty()) {
            return null;
        }
        BookingRequest removed = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return removed;
    }

    /**
     * Returns the next booking request at the front without removing it.
     * Returns null if the queue is empty.
     * Time Complexity: O(1)
     */
    public BookingRequest peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    /**
     * Displays all pending booking requests in FIFO order (front to rear).
     * Time Complexity: O(n)
     */
    public void displayPendingRequests() {
        if (isEmpty()) {
            System.out.println("No pending booking requests.");
            return;
        }
        Node current = front;
        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
    }

    /**
     * Copies all queued booking requests into a temporary array without dequeuing them.
     * Time Complexity: O(n)
     */
    public BookingRequest[] toArray() {
        BookingRequest[] result = new BookingRequest[size];
        Node current = front;
        int index = 0;
        while (current != null) {
            result[index++] = current.data;
            current = current.next;
        }
        return result;
    }
}
