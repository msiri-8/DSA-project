import java.util.*;

/*
 * SMART LIBRARY SEAT RESERVATION SYSTEM
 * ======================================
 * CO1 - Merge Sort, Bubble Sort, Binary Search
 * CO2 - Doubly Linked List (history), Singly Linked List (waitlist), Cycle Detection
 * CO3 - Stack (undo), Circular Queue (slots), Min-Heap (priority)
 * CO4 - Custom Hash Table, HashMap, TreeMap
 */

// ===================== DATA MODELS =====================

class Student {
    String name, roll, cluster, programme;
    int year;

    Student(String name, String roll, String cluster, String programme, int year) {
        this.name = name;
        this.roll = roll;
        this.cluster = cluster;
        this.programme = programme;
        this.year = year;
    }

    public String toString() {
        return name + " | Roll: " + roll + " | Cluster: " + cluster + " | " + programme + " Year " + year;
    }
}

class Seat {
    int id;
    String zone;
    boolean booked;
    String bookedBy, slot;

    Seat(int id, String zone) {
        this.id = id;
        this.zone = zone;
        this.booked = false;
    }

    public String toString() {
        if (booked)
            return "Seat " + id + " [" + zone + "] - BOOKED by " + bookedBy + " | Slot: " + slot;
        return "Seat " + id + " [" + zone + "] - AVAILABLE";
    }
}

class Reservation {
    String roll;
    int seatId;
    String slot;

    Reservation(String roll, int seatId, String slot) {
        this.roll = roll;
        this.seatId = seatId;
        this.slot = slot;
    }

    public String toString() {
        return "Roll: " + roll + " | Seat: " + seatId + " | Slot: " + slot;
    }
}

// ===================== CO2: DOUBLY LINKED LIST (Reservation History)
// =====================
// Operations: insert at tail, traverse backward, delete last

class DLLNode {
    Reservation data;
    DLLNode prev, next;

    DLLNode(Reservation data) {
        this.data = data;
    }
}

class ReservationHistory {
    DLLNode head, tail;

    // Insert at tail - O(1)
    void add(Reservation r) {
        DLLNode node = new DLLNode(r);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
    }

    // Remove last - O(1)
    Reservation removeLast() {
        if (tail == null)
            return null;
        Reservation r = tail.data;
        if (head == tail) {
            head = tail = null;
        } else {
            tail = tail.prev;
            tail.next = null;
        }
        return r;
    }

    // Traverse backwards (latest first) - O(n)
    void showLatestFirst() {
        if (tail == null) {
            System.out.println("  No history.");
            return;
        }
        DLLNode cur = tail;
        int i = 1;
        while (cur != null) {
            System.out.println("  " + i++ + ". " + cur.data);
            cur = cur.prev;
        }
    }
}

// ===================== CO2: SINGLY LINKED LIST (Waitlist) + CYCLE DETECTION
// =====================

class SLLNode {
    String roll;
    int seatId;
    SLLNode next;

    SLLNode(String roll, int seatId) {
        this.roll = roll;
        this.seatId = seatId;
    }
}

class Waitlist {
    SLLNode head;

    // Add to end - O(n)
    void add(String roll, int seatId) {
        SLLNode node = new SLLNode(roll, seatId);
        if (head == null) {
            head = node;
            return;
        }
        SLLNode cur = head;
        while (cur.next != null)
            cur = cur.next;
        cur.next = node;
    }

    // Remove from front - O(1)
    SLLNode remove() {
        if (head == null)
            return null;
        SLLNode n = head;
        head = head.next;
        return n;
    }

    // Floyd's Cycle Detection - O(n)
    boolean hasCycle() {
        SLLNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast)
                return true;
        }
        return false;
    }

    void show() {
        if (head == null) {
            System.out.println("  Waitlist empty.");
            return;
        }
        SLLNode cur = head;
        int i = 1;
        while (cur != null) {
            System.out.println("  " + i++ + ". Roll: " + cur.roll + " wants Seat " + cur.seatId);
            cur = cur.next;
        }
    }
}

// ===================== CO3: STACK (Undo Last Reservation)
// =====================

class UndoStack {
    Reservation[] stack = new Reservation[50];
    int top = -1;

    void push(Reservation r) {
        if (top < 49)
            stack[++top] = r;
    }

    Reservation pop() {
        return top == -1 ? null : stack[top--];
    }

    boolean isEmpty() {
        return top == -1;
    }
}

// ===================== CO3: CIRCULAR QUEUE (Time Slots) =====================

class SlotQueue {
    String[] slots;
    int front, rear, size, cap;

    SlotQueue(String[] timeSlots) {
        cap = timeSlots.length;
        slots = new String[cap];
        front = 0;
        rear = -1;
        size = 0;
        for (String s : timeSlots)
            enqueue(s);
    }

    void enqueue(String s) {
        if (size == cap)
            return;
        rear = (rear + 1) % cap;
        slots[rear] = s;
        size++;
    }

    String dequeue() {
        if (size == 0)
            return null;
        String s = slots[front];
        front = (front + 1) % cap;
        size--;
        return s;
    }

    void show() {
        System.out.print("  Available Slots: ");
        for (int i = 0; i < size; i++)
            System.out.print("[" + slots[(front + i) % cap] + "] ");
        System.out.println();
    }
}

// ===================== CO3: MIN-HEAP (Priority Queue by Year)
// =====================
// Lower year number = higher priority (seniors first)

class HeapEntry {
    String roll, name;
    int priority, seatId;

    HeapEntry(String roll, String name, int priority, int seatId) {
        this.roll = roll;
        this.name = name;
        this.priority = priority;
        this.seatId = seatId;
    }
}

class PriorityHeap {
    HeapEntry[] heap = new HeapEntry[100];
    int size = 0;

    int parent(int i) {
        return (i - 1) / 2;
    }

    int left(int i) {
        return 2 * i + 1;
    }

    int right(int i) {
        return 2 * i + 2;
    }

    void swap(int i, int j) {
        HeapEntry t = heap[i];
        heap[i] = heap[j];
        heap[j] = t;
    }

    // Insert + sift up - O(log n)
    void insert(HeapEntry e) {
        heap[size] = e;
        int i = size++;
        while (i > 0 && heap[parent(i)].priority > heap[i].priority) {
            swap(i, parent(i));
            i = parent(i);
        }
    }

    // Extract min + sift down - O(log n)
    HeapEntry extractMin() {
        if (size == 0)
            return null;
        HeapEntry min = heap[0];
        heap[0] = heap[--size];
        int i = 0;
        while (true) {
            int smallest = i, l = left(i), r = right(i);
            if (l < size && heap[l].priority < heap[smallest].priority)
                smallest = l;
            if (r < size && heap[r].priority < heap[smallest].priority)
                smallest = r;
            if (smallest == i)
                break;
            swap(i, smallest);
            i = smallest;
        }
        return min;
    }

    boolean isEmpty() {
        return size == 0;
    }

    void show() {
        if (size == 0) {
            System.out.println("  Priority queue empty.");
            return;
        }
        for (int i = 0; i < size; i++)
            System.out.println("  Roll: " + heap[i].roll + " | " + heap[i].name +
                    " | Year(Priority): " + heap[i].priority + " | Seat: " + heap[i].seatId);
    }
}

// ===================== CO4: CUSTOM HASH TABLE WITH CHAINING (Student Login)
// =====================

class StudentHashTable {
    private static final int SIZE = 16;
    private LinkedList<Student>[] table;

    @SuppressWarnings("unchecked")
    StudentHashTable() {
        table = new LinkedList[SIZE];
        for (int i = 0; i < SIZE; i++)
            table[i] = new LinkedList<>();
    }

    private int hash(String key) {
        int h = 0;
        for (char c : key.toCharArray())
            h = (h * 31 + c) % SIZE;
        return Math.abs(h);
    }

    // O(1) average insert
    void put(String roll, Student s) {
        int i = hash(roll);
        table[i].removeIf(x -> x.roll.equals(roll));
        table[i].add(s);
    }

    // O(1) average lookup
    Student get(String roll) {
        for (Student s : table[hash(roll)])
            if (s.roll.equals(roll))
                return s;
        return null;
    }

    List<Student> getAll() {
        List<Student> all = new ArrayList<>();
        for (LinkedList<Student> bucket : table)
            all.addAll(bucket);
        return all;
    }
}

// ===================== CO1: SORTING + BINARY SEARCH =====================

class Algorithms {

    // Merge Sort on Seat[] by seatId - O(n log n)
    static void mergeSort(Seat[] arr, int l, int r) {
        if (l >= r)
            return;
        int m = (l + r) / 2;
        mergeSort(arr, l, m);
        mergeSort(arr, m + 1, r);
        Seat[] L = Arrays.copyOfRange(arr, l, m + 1);
        Seat[] R = Arrays.copyOfRange(arr, m + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length)
            arr[k++] = L[i].id <= R[j].id ? L[i++] : R[j++];
        while (i < L.length)
            arr[k++] = L[i++];
        while (j < R.length)
            arr[k++] = R[j++];
    }

    // Bubble Sort on Student[] by roll number - O(n^2)
    static void bubbleSort(Student[] arr) {
        for (int i = 0; i < arr.length - 1; i++)
            for (int j = 0; j < arr.length - i - 1; j++)
                if (arr[j].roll.compareTo(arr[j + 1].roll) > 0) {
                    Student t = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = t;
                }
    }

    // Binary Search on sorted Seat[] - O(log n)
    static int binarySearch(Seat[] sorted, int targetId) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (sorted[mid].id == targetId)
                return mid;
            else if (sorted[mid].id < targetId)
                lo = mid + 1;
            else
                hi = mid - 1;
        }
        return -1;
    }
}

// ===================== MAIN SYSTEM =====================

public class SmartLibrarySystem {

    static Scanner sc = new Scanner(System.in);
    static Student currentStudent = null;

    // CO4: HashMap for O(1) seat lookup
    static HashMap<Integer, Seat> seats = new HashMap<>();

    // CO4: Custom Hash Table for student login
    static StudentHashTable students = new StudentHashTable();

    // CO2: Doubly Linked List - reservation history
    static ReservationHistory history = new ReservationHistory();

    // CO2: Singly Linked List - waitlist
    static Waitlist waitlist = new Waitlist();

    // CO3: Stack - undo
    static UndoStack undoStack = new UndoStack();

    // CO3: Circular Queue - time slots
    static SlotQueue slotQueue = new SlotQueue(new String[] {
            "08:00-10:00", "10:00-12:00", "12:00-14:00",
            "14:00-16:00", "16:00-18:00", "18:00-20:00"
    });

    // CO3: Min-Heap - priority queue
    static PriorityHeap heap = new PriorityHeap();

    // CO4: TreeMap - sorted active reservations
    static TreeMap<Integer, Reservation> activeReservations = new TreeMap<>();

    // Setup 20 seats
    static void initSeats() {
        String[] zones = { "Quiet", "Group", "Computer", "Reading" };
        for (int i = 1; i <= 20; i++)
            seats.put(i, new Seat(i, zones[i % zones.length]));
        // Pre-book a few seats for demo
        for (int id : new int[] { 2, 5, 9 }) {
            Seat s = seats.get(id);
            s.booked = true;
            s.bookedBy = "DEMO";
            s.slot = "08:00-10:00";
        }
    }

    // Login / Register
    static boolean login() {
        System.out.println("\n===== STUDENT LOGIN =====");
        System.out.print("Name        : ");
        String name = sc.nextLine().trim();
        System.out.print("Roll Number : ");
        String roll = sc.nextLine().trim().toUpperCase();
        System.out.print("Cluster     : ");
        String cluster = sc.nextLine().trim().toUpperCase();
        System.out.print("Programme   : ");
        String prog = sc.nextLine().trim();
        System.out.print("Year (1-4)  : ");
        int year;
        try {
            year = Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Invalid year.");
            return false;
        }

        // CO4: O(1) lookup in custom hash table
        Student existing = students.get(roll);
        if (existing != null) {
            currentStudent = existing;
            System.out.println("Welcome back, " + currentStudent.name + "!");
        } else {
            currentStudent = new Student(name, roll, cluster, prog, year);
            students.put(roll, currentStudent);
            System.out.println("Registered and logged in!");
        }
        System.out.println(currentStudent);
        return true;
    }

    // Show available seats using Merge Sort (CO1)
    static void showAvailableSeats() {
        System.out.println("\n--- Available Seats  ---");
        Seat[] arr = seats.values().toArray(new Seat[0]);
        Algorithms.mergeSort(arr, 0, arr.length - 1);
        int count = 0;
        for (Seat s : arr) {
            if (!s.booked) {
                System.out.println("  " + s);
                count++;
            }
        }
        System.out.println("  Total Available: " + count);
    }

    // Reserve a seat
    static void reserveSeat() {
        showAvailableSeats();
        slotQueue.show();

        System.out.print("\nEnter Seat ID to book (0 to cancel): ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Invalid input.");
            return;
        }
        if (id == 0)
            return;

        // CO4: HashMap O(1) lookup
        Seat seat = seats.get(id);
        if (seat == null) {
            System.out.println("Seat not found!");
            return;
        }

        if (seat.booked) {
            System.out.println("Seat " + id + " is already booked.");
            System.out.print("Join waitlist? (y/n): ");
            if (sc.nextLine().trim().equalsIgnoreCase("y")) {
                waitlist.add(currentStudent.roll, id); // CO2: SLL insert
                System.out.println("Added to waitlist.");
                if (waitlist.hasCycle()) // CO2: Floyd's algorithm
                    System.out.println("WARNING: Cycle detected in waitlist!");
            }
            return;
        }

        // CO3: Get next slot from Circular Queue
        String chosenSlot = slotQueue.dequeue();
        if (chosenSlot == null) {
            System.out.println("No time slots available!");
            return;
        }

        seat.booked = true;
        seat.bookedBy = currentStudent.roll;
        seat.slot = chosenSlot;

        Reservation res = new Reservation(currentStudent.roll, id, chosenSlot);
        history.add(res); // CO2: DLL
        undoStack.push(res); // CO3: Stack
        activeReservations.put(id, res); // CO4: TreeMap
        heap.insert(new HeapEntry(currentStudent.roll, currentStudent.name, currentStudent.year, id)); // CO3: Heap

        System.out.println("\n✔ Reservation Confirmed!");
        System.out.println("  " + res);
    }

    // Undo last reservation using Stack (CO3)
    static void undoReservation() {
        System.out.println("\n===== UNDO  =====");
        Reservation last = undoStack.pop();
        if (last == null) {
            System.out.println("Nothing to undo.");
            return;
        }

        Seat seat = seats.get(last.seatId);
        if (seat != null) {
            seat.booked = false;
            seat.bookedBy = null;
            seat.slot = null;
        }
        activeReservations.remove(last.seatId);
        history.removeLast();

        System.out.println("Undone: " + last);

        // Notify waitlist (CO2: SLL traverse)
        SLLNode w = waitlist.head;
        while (w != null) {
            if (w.seatId == last.seatId) {
                System.out.println("  Note: " + w.roll + " on waitlist can now book Seat " + last.seatId);
                waitlist.remove();
                break;
            }
            w = w.next;
        }
    }

    // View all reservations via TreeMap (CO4)
    static void viewReservations() {
        System.out.println("\n===== ACTIVE RESERVATIONS  =====");
        if (activeReservations.isEmpty()) {
            System.out.println("  None.");
            return;
        }
        for (Reservation r : activeReservations.values())
            System.out.println("  " + r);
    }

    // View history via DLL (CO2)
    static void viewHistory() {
        System.out.println("\n===== HISTORY  =====");
        history.showLatestFirst();
    }

    // View and process priority queue via Min-Heap (CO3)
    static void viewPriorityQueue() {
        System.out.println("\n===== PRIORITY QUEUE =====");
        heap.show();
        if (!heap.isEmpty()) {
            HeapEntry top = heap.extractMin();
            System.out.println(
                    "  ★ Highest Priority: " + top.name + " (Year " + top.priority + ", Seat " + top.seatId + ")");
        }
    }

    // View waitlist (CO2: SLL + Floyd's cycle detection)
    static void viewWaitlist() {
        System.out.println("\n===== WAITLIST  =====");
        waitlist.show();
        System.out.println("  Cycle check (Floyd's): " + (waitlist.hasCycle() ? "CYCLE DETECTED!" : "No cycle."));
    }

    // Search seat by ID using Binary Search (CO1)
    static void searchSeat() {
        System.out.println("\n===== SEARCH SEAT  =====");
        System.out.print("Enter Seat ID: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Invalid.");
            return;
        }

        Seat[] sorted = seats.values().toArray(new Seat[0]);
        Algorithms.mergeSort(sorted, 0, sorted.length - 1);
        int idx = Algorithms.binarySearch(sorted, id);
        System.out.println(idx == -1 ? "  Seat not found." : "  Found: " + sorted[idx]);
    }

    // View students sorted using Bubble Sort (CO1)
    static void viewStudents() {
        System.out.println("\n===== REGISTERED STUDENTS  =====");
        List<Student> all = students.getAll();
        if (all.isEmpty()) {
            System.out.println("  None.");
            return;
        }
        Student[] arr = all.toArray(new Student[0]);
        Algorithms.bubbleSort(arr);
        for (Student s : arr)
            System.out.println("  " + s);
    }

    // Main menu
    static void menu() {
        while (true) {
            System.out.println("\n========== MENU ==========");
            System.out.println("Logged in: " + currentStudent.name + " [" + currentStudent.roll + "]");
            System.out.println("  1. Reserve a Seat  "); // (CO1, CO3, CO4)");
            System.out.println("  2. Undo Last Reservation  "); // (CO3 - Stack)");
            System.out.println("  3. View Active Reservations"); // (CO4 - TreeMap)");
            System.out.println("  4. View Reservation History "); // (CO2 - DLL)");
            System.out.println("  5. View Priority Queue "); // (CO3 - Min-Heap)");
            System.out.println("  6. View Waitlist   "); // (CO2 - SLL)");
            System.out.println("  7. Search Seat by ID "); // (CO1 - Binary Search)");
            System.out.println("  8. View Registered Students "); // (CO1 - Bubble Sort)");
            System.out.println("  9. Logout");
            System.out.print("Choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    reserveSeat();
                    break;
                case "2":
                    undoReservation();
                    break;
                case "3":
                    viewReservations();
                    break;
                case "4":
                    viewHistory();
                    break;
                case "5":
                    viewPriorityQueue();
                    break;
                case "6":
                    viewWaitlist();
                    break;
                case "7":
                    searchSeat();
                    break;
                case "8":
                    viewStudents();
                    break;
                case "9":
                    System.out.println("Logged out. Bye, " + currentStudent.name + "!");
                    currentStudent = null;
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static void main(String[] args) {
        initSeats();

        System.out.println("==========================================");
        System.out.println("  SMART LIBRARY SEAT RESERVATION SYSTEM  ");
        System.out.println("==========================================");
        while (true) {
            System.out.println("\n1. Login\n2. Exit");
            System.out.print("Choice: ");
            String opt = sc.nextLine().trim();
            if (opt.equals("1")) {
                if (login())
                    menu();
            } else if (opt.equals("2")) {
                System.out.println("Goodbye!");
                break;
            }
        }
        sc.close();
    }
}