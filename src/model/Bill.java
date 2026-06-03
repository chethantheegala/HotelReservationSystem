package model;

import java.sql.Date;import java.sql.Timestamp;
public class Bill {
    private int    billId;
    private int    reservationId;
    private double roomCharges;
    private double serviceCharges;
    private double taxAmount;
    private double totalAmount;
    private String paymentMethod;
    private boolean paid;

    private static final double TAX_RATE = 0.18; // 18% GST

    public Bill(int reservationId, double roomCharges, double serviceCharges) {
        this.reservationId  = reservationId;
        this.roomCharges    = roomCharges;
        this.serviceCharges = serviceCharges;
        this.taxAmount      = (roomCharges + serviceCharges) * TAX_RATE;
        this.totalAmount    = roomCharges + serviceCharges + taxAmount;
        this.paymentMethod  = "CASH";
        this.paid           = false;
    }

    public int    getBillId()         { return billId; }
    public int    getReservationId()  { return reservationId; }
    public double getRoomCharges()    { return roomCharges; }
    public double getServiceCharges() { return serviceCharges; }
    public double getTaxAmount()      { return taxAmount; }
    public double getTotalAmount()    { return totalAmount; }
    public String getPaymentMethod()  { return paymentMethod; }
    public boolean isPaid()           { return paid; }

    public void setBillId(int id)              { this.billId = id; }
    public void setPaymentMethod(String method){ this.paymentMethod = method; }
    public void setPaid(boolean paid)          { this.paid = paid; }

    public void printBill() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║        HOTEL RESERVATION BILL        ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf( "║  Reservation # : %-19d ║%n", reservationId);
        System.out.printf( "║  Room Charges  : ₹%-18.2f ║%n", roomCharges);
        System.out.printf( "║  Service Chrgs : ₹%-18.2f ║%n", serviceCharges);
        System.out.printf( "║  GST (18%%)     : ₹%-18.2f ║%n", taxAmount);
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf( "║  TOTAL         : ₹%-18.2f ║%n", totalAmount);
        System.out.printf( "║  Payment       : %-19s ║%n", paymentMethod);
        System.out.printf( "║  Status        : %-19s ║%n", paid ? "PAID" : "UNPAID");
        System.out.println("╚══════════════════════════════════════╝");
    }
}
