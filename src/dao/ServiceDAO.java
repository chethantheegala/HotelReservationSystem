package dao;

import model.*;import java.sql.Date;import java.util.List;
public interface ServiceDAO {
    List<RoomService> getAllServices();
    boolean           orderService(int reservationId, int serviceId, int quantity);
    double            getTotalServiceCharges(int reservationId);
}
