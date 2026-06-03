package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class BillDAOImpl implements BillDAO {

    @Override
    public int generateBill(Bill bill) {
        String sql = """
            INSERT INTO bills (reservation_id, room_charges, service_charges,
                               tax_amount, total_amount, payment_method, paid)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    bill.getReservationId());
            ps.setDouble(2, bill.getRoomCharges());
            ps.setDouble(3, bill.getServiceCharges());
            ps.setDouble(4, bill.getTaxAmount());
            ps.setDouble(5, bill.getTotalAmount());
            ps.setString(6, bill.getPaymentMethod());
            ps.setBoolean(7, bill.isPaid());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            System.err.println("[BillDAO] generateBill error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public Bill getBillByReservation(int reservationId) {
        String sql = "SELECT * FROM bills WHERE reservation_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Bill bill = new Bill(
                    rs.getInt("reservation_id"),
                    rs.getDouble("room_charges"),
                    rs.getDouble("service_charges")
                );
                bill.setBillId(rs.getInt("bill_id"));
                bill.setPaymentMethod(rs.getString("payment_method"));
                bill.setPaid(rs.getBoolean("paid"));
                return bill;
            }
        } catch (SQLException e) {
            System.err.println("[BillDAO] getBill error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean markAsPaid(int billId, String paymentMethod) {
        String sql = "UPDATE bills SET paid = TRUE, payment_method = ? WHERE bill_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, paymentMethod);
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BillDAO] markAsPaid error: " + e.getMessage());
        }
        return false;
    }
}
