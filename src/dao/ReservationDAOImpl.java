package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class ReservationDAOImpl implements ReservationDAO {

    @Override
    public int createReservation(Reservation res) {
        String sql = """
            INSERT INTO reservations (guest_id, room_number, check_in, check_out,
                                      adults, children, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    res.getGuestId());
            ps.setString(2, res.getRoomNumber());
            ps.setDate(3,   res.getCheckIn());
            ps.setDate(4,   res.getCheckOut());
            ps.setInt(5,    res.getAdults());
            ps.setInt(6,    res.getChildren());
            ps.setString(7, res.getStatus());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            System.err.println("[ReservationDAO] createReservation error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public Reservation getReservationById(int id) {
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapReservation(rs);
        } catch (SQLException e) {
            System.err.println("[ReservationDAO] getById error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Reservation> getReservationsByGuest(int guestId) {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE guest_id = ? ORDER BY check_in DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReservation(rs));
        } catch (SQLException e) {
            System.err.println("[ReservationDAO] getByGuest error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Reservation> getActiveReservations() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status IN ('CONFIRMED','CHECKED_IN') ORDER BY check_in";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapReservation(rs));
        } catch (SQLException e) {
            System.err.println("[ReservationDAO] getActive error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean updateStatus(int reservationId, String status) {
        String sql = "UPDATE reservations SET status = ? WHERE reservation_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reservationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ReservationDAO] updateStatus error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isRoomAvailable(String roomNumber, Date checkIn, Date checkOut) {
        String sql = """
            SELECT COUNT(*) FROM reservations
            WHERE room_number = ?
              AND status NOT IN ('CANCELLED','CHECKED_OUT')
              AND check_in < ? AND check_out > ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.setDate(2, checkOut);
            ps.setDate(3, checkIn);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0;
        } catch (SQLException e) {
            System.err.println("[ReservationDAO] isRoomAvailable error: " + e.getMessage());
        }
        return false;
    }

    private Reservation mapReservation(ResultSet rs) throws SQLException {
        Reservation r = new Reservation(
            rs.getInt("guest_id"), rs.getString("room_number"),
            rs.getDate("check_in"), rs.getDate("check_out"),
            rs.getInt("adults"),   rs.getInt("children")
        );
        r.setReservationId(rs.getInt("reservation_id"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}
