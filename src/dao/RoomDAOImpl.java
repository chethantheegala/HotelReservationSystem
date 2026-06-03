package dao;

import db.DBConnection;
import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAOImpl implements RoomDAO {

    /** Maps a ResultSet row to the correct Room subclass (Polymorphism) */
    private Room mapRoom(ResultSet rs) throws SQLException {
        String roomNumber = rs.getString("room_number");
        int    floor      = rs.getInt("floor");
        String status     = rs.getString("status");
        String typeName   = rs.getString("type_name");

        return switch (typeName) {
            case "STANDARD" -> new StandardRoom(roomNumber, floor, status);
            case "DELUXE"   -> new DeluxeRoom(roomNumber, floor, status);
            case "SUITE"    -> new Suite(roomNumber, floor, status);
            default -> throw new IllegalArgumentException("Unknown room type: " + typeName);
        };
    }

    @Override
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = """
            SELECT r.room_number, r.floor, r.status, rt.type_name
            FROM rooms r JOIN room_types rt ON r.type_id = rt.type_id
            ORDER BY r.room_number
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) rooms.add(mapRoom(rs));
        } catch (SQLException e) {
            System.err.println("[RoomDAO] getAllRooms error: " + e.getMessage());
        }
        return rooms;
    }

    @Override
    public Room getRoomByNumber(String roomNumber) {
        String sql = """
            SELECT r.room_number, r.floor, r.status, rt.type_name
            FROM rooms r JOIN room_types rt ON r.type_id = rt.type_id
            WHERE r.room_number = ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRoom(rs);
        } catch (SQLException e) {
            System.err.println("[RoomDAO] getRoomByNumber error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns rooms NOT booked in the given date range.
     * Uses a NOT EXISTS subquery — key JDBC pattern for date-range availability.
     */
    @Override
    public List<Room> getAvailableRooms(Date checkIn, Date checkOut, String type) {
        List<Room> rooms = new ArrayList<>();
        String typeFilter = (type != null && !type.isBlank()) ? "AND rt.type_name = ?" : "";
        String sql = """
            SELECT r.room_number, r.floor, r.status, rt.type_name
            FROM rooms r JOIN room_types rt ON r.type_id = rt.type_id
            WHERE r.status = 'AVAILABLE'
            """ + typeFilter + """
            AND NOT EXISTS (
                SELECT 1 FROM reservations res
                WHERE res.room_number = r.room_number
                  AND res.status NOT IN ('CANCELLED','CHECKED_OUT')
                  AND res.check_in  < ?
                  AND res.check_out > ?
            )
            ORDER BY rt.price_per_night
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            int idx = 1;
            if (type != null && !type.isBlank()) ps.setString(idx++, type);
            ps.setDate(idx++, checkOut);
            ps.setDate(idx,   checkIn);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) rooms.add(mapRoom(rs));
        } catch (SQLException e) {
            System.err.println("[RoomDAO] getAvailableRooms error: " + e.getMessage());
        }
        return rooms;
    }

    @Override
    public boolean updateRoomStatus(String roomNumber, String status) {
        String sql = "UPDATE rooms SET status = ? WHERE room_number = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, roomNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[RoomDAO] updateRoomStatus error: " + e.getMessage());
        }
        return false;
    }
}
