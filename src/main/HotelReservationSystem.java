package main;

import db.DBConnection;
import model.*;
import service.HotelService;
import util.ConsoleHelper;
import java.sql.Date;
import java.util.List;

/**
 * Entry point — console-driven Hotel Reservation System.
 * Run: java -cp .:mysql-connector-java.jar main.HotelReservationSystem
 */
public class HotelReservationSystem {

    private static final HotelService service = new HotelService();

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║      WELCOME TO GRAND JAVA HOTEL             ║");
        System.out.println("║      Reservation Management System           ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            ConsoleHelper.printHeader("Main Menu");
            System.out.println("  1. Search Available Rooms");
            System.out.println("  2. Register New Guest");
            System.out.println("  3. Book a Room");
            System.out.println("  4. Check In");
            System.out.println("  5. Order Room Service");
            System.out.println("  6. Check Out & Generate Bill");
            System.out.println("  7. Cancel Reservation");
            System.out.println("  8. View All Rooms");
            System.out.println("  9. View Active Reservations");
            System.out.println("  10. View Guest History");
            System.out.println("  0. Exit");
            ConsoleHelper.printDivider();

            int choice = ConsoleHelper.readInt("  Enter choice: ");
            switch (choice) {
                case 1  -> searchRooms();
                case 2  -> registerGuest();
                case 3  -> bookRoom();
                case 4  -> checkIn();
                case 5  -> orderService();
                case 6  -> checkOut();
                case 7  -> cancelReservation();
                case 8  -> viewAllRooms();
                case 9  -> viewActiveReservations();
                case 10 -> viewGuestHistory();
                case 0  -> running = false;
                default -> System.out.println("  Invalid choice. Try again.");
            }
        }

        DBConnection.closeConnection();
        System.out.println("\n  Thank you for using Grand Java Hotel. Goodbye!");
    }

    // ── 1. Search Available Rooms ─────────────────────────────────────────────
    private static void searchRooms() {
        ConsoleHelper.printHeader("Search Available Rooms");
        Date checkIn  = ConsoleHelper.readDate("  Check-in date");
        Date checkOut = ConsoleHelper.readDate("  Check-out date");
        System.out.println("  Room type (STANDARD / DELUXE / SUITE / leave blank for all): ");
        String type   = ConsoleHelper.readString("  Type: ");

        List<Room> rooms = service.searchAvailableRooms(checkIn, checkOut, type.isEmpty() ? null : type.toUpperCase());
        ConsoleHelper.printDivider();
        if (rooms.isEmpty()) {
            System.out.println("  No rooms available for the selected dates and type.");
        } else {
            System.out.printf("  %-6s %-10s %-7s %-15s %s%n", "Room", "Type", "Floor", "Price/Night", "Status");
            ConsoleHelper.printDivider();
            rooms.forEach(r -> System.out.printf("  %-6s %-10s %-7d ₹%-14.0f %s%n",
                r.getRoomNumber(), r.getTypeName(), r.getFloor(), r.getPricePerNight(), r.getStatus()));
        }
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 2. Register Guest ─────────────────────────────────────────────────────
    private static void registerGuest() {
        ConsoleHelper.printHeader("Register New Guest");
        String name    = ConsoleHelper.readString("  Full name    : ");
        String email   = ConsoleHelper.readString("  Email        : ");
        String phone   = ConsoleHelper.readString("  Phone        : ");
        String idProof = ConsoleHelper.readString("  ID Proof No. : ");

        int guestId = service.registerGuest(name, email, phone, idProof);
        if (guestId > 0)
            System.out.println("  Guest registered successfully. Guest ID: " + guestId);
        else
            System.out.println("  Failed to register guest.");
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 3. Book a Room ────────────────────────────────────────────────────────
    private static void bookRoom() {
        ConsoleHelper.printHeader("Book a Room");
        int    guestId    = ConsoleHelper.readInt("  Guest ID    : ");
        String roomNumber = ConsoleHelper.readString("  Room number : ");
        Date   checkIn    = ConsoleHelper.readDate("  Check-in date");
        Date   checkOut   = ConsoleHelper.readDate("  Check-out date");
        int    adults     = ConsoleHelper.readInt("  Adults      : ");
        int    children   = ConsoleHelper.readInt("  Children    : ");

        // Show room summary before confirming
        Room room = service.getRoomDetails(roomNumber);
        if (room == null) { System.out.println("  Room not found."); return; }

        long nights = (checkOut.getTime() - checkIn.getTime()) / (1000 * 60 * 60 * 24);
        System.out.println("\n  ── Booking Summary ──────────────────────");
        System.out.println("  " + room);
        System.out.printf ("  Description : %s%n", room.getRoomDescription());
        System.out.printf ("  Nights      : %d%n", nights);
        System.out.printf ("  Est. Room   : ₹%.2f (excl. services & tax)%n", room.calculateStayCost((int) nights));
        System.out.println("  ─────────────────────────────────────────");

        String confirm = ConsoleHelper.readString("  Confirm booking? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) { System.out.println("  Booking cancelled."); return; }

        int resId = service.bookRoom(guestId, roomNumber, checkIn, checkOut, adults, children);
        if (resId > 0)
            System.out.println("  Booking successful! Reservation ID: " + resId);
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 4. Check In ───────────────────────────────────────────────────────────
    private static void checkIn() {
        ConsoleHelper.printHeader("Check In");
        int resId = ConsoleHelper.readInt("  Reservation ID: ");
        Reservation res = service.getReservation(resId);
        if (res == null) { System.out.println("  Reservation not found."); return; }

        System.out.println("  " + res);
        if (service.checkIn(resId))
            System.out.println("  Check-in successful. Welcome to Grand Java Hotel!");
        else
            System.out.println("  Check-in failed.");
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 5. Order Room Service ─────────────────────────────────────────────────
    private static void orderService() {
        ConsoleHelper.printHeader("Order Room Service");
        int resId = ConsoleHelper.readInt("  Reservation ID: ");

        List<RoomService> services = service.getAvailableServices();
        System.out.println();
        services.forEach(s -> System.out.println("  " + s));
        ConsoleHelper.printDivider();

        int serviceId = ConsoleHelper.readInt("  Service ID  : ");
        int quantity  = ConsoleHelper.readInt("  Quantity    : ");

        if (service.orderRoomService(resId, serviceId, quantity))
            System.out.println("  Room service ordered successfully!");
        else
            System.out.println("  Failed to order service.");
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 6. Check Out ──────────────────────────────────────────────────────────
    private static void checkOut() {
        ConsoleHelper.printHeader("Check Out & Generate Bill");
        int resId = ConsoleHelper.readInt("  Reservation ID: ");
        System.out.println("  Payment method (CASH / CARD / UPI): ");
        String payMethod = ConsoleHelper.readString("  Method: ").toUpperCase();

        Bill bill = service.checkOut(resId, payMethod);
        if (bill != null) {
            System.out.println();
            bill.printBill();
        }
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 7. Cancel Reservation ─────────────────────────────────────────────────
    private static void cancelReservation() {
        ConsoleHelper.printHeader("Cancel Reservation");
        int resId = ConsoleHelper.readInt("  Reservation ID: ");
        if (service.cancelReservation(resId))
            System.out.println("  Reservation #" + resId + " cancelled. Room is now available.");
        else
            System.out.println("  Cancellation failed.");
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 8. View All Rooms ─────────────────────────────────────────────────────
    private static void viewAllRooms() {
        ConsoleHelper.printHeader("All Rooms");
        List<Room> rooms = service.getAllRooms();
        System.out.printf("  %-6s %-10s %-7s %-15s %s%n", "Room", "Type", "Floor", "Price/Night", "Status");
        ConsoleHelper.printDivider();
        rooms.forEach(r -> System.out.printf("  %-6s %-10s %-7d ₹%-14.0f %s%n",
            r.getRoomNumber(), r.getTypeName(), r.getFloor(), r.getPricePerNight(), r.getStatus()));
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 9. Active Reservations ────────────────────────────────────────────────
    private static void viewActiveReservations() {
        ConsoleHelper.printHeader("Active Reservations");
        List<Reservation> list = service.getActiveReservations();
        if (list.isEmpty()) { System.out.println("  No active reservations."); }
        else list.forEach(r -> System.out.println("  " + r));
        ConsoleHelper.pressEnterToContinue();
    }

    // ── 10. Guest History ─────────────────────────────────────────────────────
    private static void viewGuestHistory() {
        ConsoleHelper.printHeader("Guest Reservation History");
        int guestId = ConsoleHelper.readInt("  Guest ID: ");
        Guest guest = service.findGuest(guestId);
        if (guest == null) { System.out.println("  Guest not found."); return; }

        System.out.println("  Guest: " + guest);
        ConsoleHelper.printDivider();
        List<Reservation> history = service.getGuestReservations(guestId);
        if (history.isEmpty()) System.out.println("  No reservations found.");
        else history.forEach(r -> System.out.println("  " + r));
        ConsoleHelper.pressEnterToContinue();
    }
}
