package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class GuestDAOImpl implements GuestDAO {

    @Override
    public int addGuest(Guest guest) {
        String sql = "INSERT INTO guests (full_name, email, phone, id_proof) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, guest.getFullName());
            ps.setString(2, guest.getEmail());
            ps.setString(3, guest.getPhone());
            ps.setString(4, guest.getIdProof());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            System.err.println("[GuestDAO] addGuest error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public Guest getGuestById(int guestId) {
        String sql = "SELECT * FROM guests WHERE guest_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapGuest(rs);
        } catch (SQLException e) {
            System.err.println("[GuestDAO] getGuestById error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Guest getGuestByEmail(String email) {
        String sql = "SELECT * FROM guests WHERE email = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapGuest(rs);
        } catch (SQLException e) {
            System.err.println("[GuestDAO] getGuestByEmail error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Guest> getAllGuests() {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM guests ORDER BY full_name";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapGuest(rs));
        } catch (SQLException e) {
            System.err.println("[GuestDAO] getAllGuests error: " + e.getMessage());
        }
        return list;
    }

    private Guest mapGuest(ResultSet rs) throws SQLException {
        return new Guest(
            rs.getInt("guest_id"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("id_proof")
        );
    }
}
