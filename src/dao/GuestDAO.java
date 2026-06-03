package dao;

import model.*;import java.sql.Date;import java.util.List;
public interface GuestDAO {
    int         addGuest(Guest guest);       // returns generated guest_id
    Guest       getGuestById(int guestId);
    Guest       getGuestByEmail(String email);
    List<Guest> getAllGuests();
}
