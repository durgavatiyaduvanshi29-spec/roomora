
import java.util.*;
import java.io.*;

class Room {
    int roomNumber;
    String category;
    double price;
    boolean isBooked;

    Room(int number, String category, double price) {
        this.roomNumber = number;
        this.category = category;
        this.price = price;
        this.isBooked = false;
    }
}

class Reservation {
    String customerName;
    int roomNumber;
    int days;
    double totalAmount;

    Reservation(String name, int room, int days, double amount) {
        customerName = name;
        roomNumber = room;
        this.days = days;
        totalAmount = amount;
    }
}

public class HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Reservation> bookings = new ArrayList<>();

    // Add Hotel Rooms
    static void addRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
    }

    // Find Room
    static Room findRoom(int number) {
        for (Room r : rooms) {
            if (r.roomNumber == number) {
                return r;
            }
        }
        return null;
    }

    // Display Available Rooms
    static void showRooms() {
        System.out.println("\n--- AVAILABLE ROOMS ---");

        for (Room r : rooms) {
            if (!r.isBooked) {
                System.out.println(
                    "Room: " + r.roomNumber +
                    " | Category: " + r.category +
                    " | Price: Rs." + r.price
                );
            }
        }
    }

    // Save Booking in File
    static void saveBookings() {
        try (PrintWriter pw = new PrintWriter(
                new FileWriter("bookings.txt"))) {

            for (Reservation b : bookings) {
                pw.println(b.customerName + "," +
                    b.roomNumber + "," +
                    b.days + "," +
                    b.totalAmount);
            }

        } catch (IOException e) {
            System.out.println("File saving error!");
        }
    }

    // Load Previous Bookings
    static void loadBookings() {
        File file = new File("bookings.txt");

        if (!file.exists()) return;

        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] data = line.split(",");

                if (data.length != 4) continue;

                String name = data[0];
                int number = Integer.parseInt(data[1]);
                int days = Integer.parseInt(data[2]);
                double amount = Double.parseDouble(data[3]);

                Room r = findRoom(number);

                if (r != null && !r.isBooked) {
                    bookings.add(new Reservation(
                        name, number, days, amount));
                    r.isBooked = true;
                }
            }
        } catch (Exception e) {
            System.out.println("File loading error!");
        }
    }

    // Book Room
    static void bookRoom() {
        showRooms();

        System.out.print("\nEnter Room Number: ");
        int number = sc.nextInt();
        sc.nextLine();

        Room selected = findRoom(number);

        if (selected == null || selected.isBooked) {
            System.out.println("Room not available!");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Number of Days: ");
        int days = sc.nextInt();

        if (days <= 0) {
            System.out.println("Invalid days!");
            return;
        }

        double total = selected.price * days;

        System.out.println("\n--- BOOKING DETAILS ---");
        System.out.println("Customer: " + name);
        System.out.println("Room: " + number);
        System.out.println("Total Amount: Rs." + total);

        System.out.print("Confirm Booking? (1=Yes, 0=No): ");
        int confirm = sc.nextInt();

        if (confirm != 1) {
            System.out.println("Booking cancelled!");
            return;
        }

        // Payment Simulation
        System.out.println("\n--- PAYMENT ---");
        System.out.println("Amount: Rs." + total);
        System.out.print("Enter 1 to Pay: ");
        int payment = sc.nextInt();

        if (payment == 1) {
            selected.isBooked = true;

            bookings.add(new Reservation(
                name, number, days, total));

            saveBookings();

            System.out.println("Payment Successful!");
            System.out.println("Room Booked Successfully!");
        } else {
            System.out.println("Payment Failed!");
        }
    }

    // Cancel Reservation
    static void cancelBooking() {
        System.out.print("Enter Room Number to Cancel: ");
        int number = sc.nextInt();

        for (Reservation b : bookings) {
            if (b.roomNumber == number) {

                Room r = findRoom(number);

                if (r != null) {
                    r.isBooked = false;
                }

                bookings.remove(b);
                saveBookings();

                System.out.println("Booking Cancelled!");
                return;
            }
        }

        System.out.println("Booking Not Found!");
    }

    // View Booking Details
    static void viewBookings() {
        System.out.println("\n--- BOOKING DETAILS ---");

        if (bookings.isEmpty()) {
            System.out.println("No Bookings Found!");
            return;
        }

        for (Reservation b : bookings) {
            System.out.println(
                "Customer: " + b.customerName +
                " | Room: " + b.roomNumber +
                " | Days: " + b.days +
                " | Amount: Rs." + b.totalAmount
            );
        }
    }

    // Main Method
    public static void main(String[] args) {

        addRooms();
        loadBookings();

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("     HOTEL RESERVATION SYSTEM");
            System.out.println("================================");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel Booking");
            System.out.println("4. View Booking Details");
            System.out.println("5. Exit");

            System.out.print("\nEnter Your Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    showRooms();
                    break;

                case 2:
                    bookRoom();
                    break;

                case 3:
                    cancelBooking();
                    break;

                case 4:
                    viewBookings();
                    break;

                case 5:
                    System.out.println("Thank You!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}
