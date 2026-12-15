SMART AIRPORT MANAGEMENT SYSTEM
===============================
Language: Java (Console Application)
Storage: Text Files in data/ (flights.txt, passengers.txt, tickets.txt, bookings.txt)

Implemented Data Structures (Manual):
- CustomLinkedList (Singly Linked List) -> Flight Management
- CustomHashTable (Separate Chaining)   -> Passenger Management
- CustomQueue (Linked Nodes, FIFO)      -> Pending Booking Requests

Implemented Sorting Algorithms (Manual):
- InsertionSort -> Sort Passengers by Name
- MergeSort     -> Sort Flights by Departure Time
- QuickSort     -> Sort Tickets by Price

Implemented Searching Methods (Manual):
- LinearSearch        -> Search Passengers by Name (full/partial)
- BinarySearch        -> Search Flights by Flight ID
- Hash Table Lookup   -> Retrieve Passengers by Passenger ID

How to Compile and Run (from D:\SmartAirportManagementSystem):
1. mkdir out
2. javac -d out src\Main.java src\models\*.java src\datastructures\*.java src\algorithms\*.java src\managers\*.java src\utilities\*.java
3. java -cp out Main
