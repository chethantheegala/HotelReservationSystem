package model;

import java.sql.Date;import java.sql.Timestamp;
public class Reservation {
    private int       reservationId;
    private int       guestId;
    private String    roomNumber;
    private Date      checkIn;
    private Date      checkOut;
    private int       adults;
    private int       children;
    private String    status;
    private Timestamp bookedAt;

    public Reservation() {}
    public Reservation(int guestId, String roomNumber, Date checkIn, Date checkOut,
                       int adults, int children) {
        this.guestId    = guestId;
        this.roomNumber = roomNumber;
        this.checkIn    = checkIn;
        this.checkOut   = checkOut;
        this.adults     = adults;
        this.children   = children;
        this.status     = "CONFIRMED";
    }

    public int    getReservationId() { return reservationId; }
    public int    getGuestId()       { return guestId; }
    public String getRoomNumber()    { return roomNumber; }
    public Date   getCheckIn()       { return checkIn; }
    public Date   getCheckOut()      { return checkOut; }
    public int    getAdults()        { return adults; }
    public int    getChildren()      { return children; }
    public String getStatus()        { return status; }

    public void setReservationId(int id) { this.reservationId = id; }
    public void setStatus(String status) { this.status = status; }

    public long getNights() {
        long diff = checkOut.getTime() - checkIn.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }

    @Override public String toString() {
        return String.format("Res#%d | Room %s | %s → %s | %d nights | %s",
            reservationId, roomNumber, checkIn, checkOut, getNights(), status);
    }
}
