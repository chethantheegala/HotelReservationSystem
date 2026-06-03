package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class ServiceDAOImpl implements ServiceDAO {

    @Override
    public List<RoomService> getAllServices() {
        List<RoomService> list = new ArrayList<>();
        String sql = "SELECT * FROM room_services ORDER BY service_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(new RoomService(rs.getInt("service_id"),
                                         rs.getString("service_name"),
                                         rs.getDouble("price")));
        } catch (SQLException e) {
            System.err.println("[ServiceDAO] getAllServices error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean orderService(int reservationId, int serviceId, int quantity) {
        String sql = "INSERT INTO service_orders (reservation_id, service_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.setInt(2, serviceId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ServiceDAO] orderService error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public double getTotalServiceCharges(int reservationId) {
        String sql = """
            SELECT SUM(rs.price * so.quantity)
            FROM service_orders so JOIN room_services rs ON so.service_id = rs.service_id
            WHERE so.reservation_id = ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[ServiceDAO] getTotalServiceCharges error: " + e.getMessage());
        }
        return 0.0;
    }
}
