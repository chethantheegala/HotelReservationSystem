package dao;

import model.*;import java.sql.Date;import java.util.List;
public interface BillDAO {
    int     generateBill(Bill bill);
    Bill    getBillByReservation(int reservationId);
    boolean markAsPaid(int billId, String paymentMethod);
}
