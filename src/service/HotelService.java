package service;

import dao.*;
import db.DBConnection;
import model.*;
import java.sql.*;
import java.util.List;

/**
 * Business logic layer.
 * Coordinates multiple DAOs and handles transaction management.
 */
public class HotelService {

    private final RoomDAO        roomDAO;
    private final GuestDAO       guestDAO;
    private final ReservationDAO reservationDAO;
    private final ServiceDAO     serviceDAO;
    private final BillDAO        billDAO;

    public HotelService() {
        this.roomDAO        = new RoomDAOImpl();
        this.guestDAO       = new GuestDAOImpl();
        this.reservationDAO = new ReservationDAOImpl();
        this.serviceDAO     = new ServiceDAOImpl();
        this.billDAO        = new BillDAOImpl();
    }

    // ── Room Operations ──────────────────────────────────────────────────────

    public List<Room> getAllRooms() {
        return roomDAO.getAllRooms();
    }

    public List<Room> searchAvailableRooms(Date checkIn, Date checkOut, String type) {
        return roomDAO.getAvailableRooms(checkIn, checkOut, type);
    }

    public Room getRoomDetails(String roomNumber) {
        return roomDAO.getRoomByNumber(roomNumber);
    }

    // ── Guest Operations ─────────────────────────────────────────────────────

    public int registerGuest(String name, String email, String phone, String idProof) {
        // Check for existing guest
        Guest existing = guestDAO.getGuestByEmail(email);
        if (existing != null) {
            System.out.println("[Service] Guest already exists: " + existing);
            return existing.getGuestId();
        }
        Guest guest = new Guest(0, name, email, phone, idProof);
        return guestDAO.addGuest(guest);
    }

    public Guest findGuest(int guestId)    { return guestDAO.getGuestById(guestId); }
    public List<Guest> getAllGuests()      { return guestDAO.getAllGuests(); }

    // ── Reservation Operations ───────────────────────────────────────────────

    /**
     * Full booking flow with JDBC transaction:
     * 1. Validate room availability (date-range check)
     * 2. Create reservation
     * 3. Update room status to OCCUPIED
     * All three steps succeed together or roll back.
     */
    public int bookRoom(int guestId, String roomNumber, Date checkIn, Date checkOut,
                        int adults, int children) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);  // BEGIN transaction

            // Step 1: Validate availability
            if (!reservationDAO.isRoomAvailable(roomNumber, checkIn, checkOut)) {
                System.out.println("[Service] Room " + roomNumber + " is not available for the selected dates.");
                conn.rollback();
                return -1;
            }

            // Step 2: Create reservation
            Reservation reservation = new Reservation(guestId, roomNumber, checkIn, checkOut, adults, children);
            int reservationId = reservationDAO.createReservation(reservation);
            if (reservationId == -1) throw new SQLException("Failed to create reservation.");

            // Step 3: Mark room OCCUPIED
            roomDAO.updateRoomStatus(roomNumber, "OCCUPIED");

            conn.commit();  // COMMIT transaction
            System.out.println("[Service] Booking confirmed! Reservation ID: " + reservationId);
            return reservationId;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.err.println("[Service] bookRoom failed, rolled back: " + e.getMessage());
            return -1;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
        }
    }

    public boolean checkIn(int reservationId) {
        return reservationDAO.updateStatus(reservationId, "CHECKED_IN");
    }

    /**
     * Check-out flow with transaction:
     * 1. Calculate room charges
     * 2. Get total service charges
     * 3. Generate bill
     * 4. Update reservation to CHECKED_OUT
     * 5. Free up the room (AVAILABLE)
     */
    public Bill checkOut(int reservationId, String paymentMethod) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Reservation res = reservationDAO.getReservationById(reservationId);
            if (res == null) { System.out.println("Reservation not found."); return null; }

            Room room = roomDAO.getRoomByNumber(res.getRoomNumber());
            if (room == null) { System.out.println("Room not found."); return null; }

            double roomCharges    = room.calculateStayCost((int) res.getNights());
            double serviceCharges = serviceDAO.getTotalServiceCharges(reservationId);

            Bill bill = new Bill(reservationId, roomCharges, serviceCharges);
            bill.setPaymentMethod(paymentMethod);
            bill.setPaid(true);

            int billId = billDAO.generateBill(bill);
            if (billId == -1) throw new SQLException("Failed to generate bill.");
            bill.setBillId(billId);

            billDAO.markAsPaid(billId, paymentMethod);
            reservationDAO.updateStatus(reservationId, "CHECKED_OUT");
            roomDAO.updateRoomStatus(res.getRoomNumber(), "AVAILABLE");

            conn.commit();
            System.out.println("[Service] Check-out complete. Bill ID: " + billId);
            return bill;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.err.println("[Service] checkOut failed, rolled back: " + e.getMessage());
            return null;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
        }
    }

    public boolean cancelReservation(int reservationId) {
        Reservation res = reservationDAO.getReservationById(reservationId);
        if (res == null) return false;
        boolean updated = reservationDAO.updateStatus(reservationId, "CANCELLED");
        if (updated) roomDAO.updateRoomStatus(res.getRoomNumber(), "AVAILABLE");
        return updated;
    }

    public List<Reservation> getActiveReservations()         { return reservationDAO.getActiveReservations(); }
    public Reservation getReservation(int reservationId)     { return reservationDAO.getReservationById(reservationId); }
    public List<Reservation> getGuestReservations(int gId)  { return reservationDAO.getReservationsByGuest(gId); }

    // ── Room Service Operations ───────────────────────────────────────────────

    public List<RoomService> getAvailableServices()          { return serviceDAO.getAllServices(); }

    public boolean orderRoomService(int reservationId, int serviceId, int quantity) {
        return serviceDAO.orderService(reservationId, serviceId, quantity);
    }

    // ── Bill Operations ───────────────────────────────────────────────────────

    public Bill getBill(int reservationId) {
        return billDAO.getBillByReservation(reservationId);
    }
}
