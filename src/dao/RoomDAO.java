package dao;

import model.*;import java.sql.Date;import java.util.List;
public interface RoomDAO {
    List<Room>  getAllRooms();
    Room        getRoomByNumber(String roomNumber);
    List<Room>  getAvailableRooms(Date checkIn, Date checkOut, String type);
    boolean     updateRoomStatus(String roomNumber, String status);
}
