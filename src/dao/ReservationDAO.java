package dao;

import model.*;import java.sql.Date;import java.util.List;
public interface ReservationDAO {
    int             createReservation(Reservation reservation);  // returns reservation_id
    Reservation     getReservationById(int reservationId);
    List<Reservation> getReservationsByGuest(int guestId);
    List<Reservation> getActiveReservations();
    boolean         updateStatus(int reservationId, String status);
    boolean         isRoomAvailable(String roomNumber, Date checkIn, Date checkOut);
}
