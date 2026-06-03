package model;

import java.sql.Date;import java.sql.Timestamp;
public class RoomService {
    private int    serviceId;
    private String serviceName;
    private double price;

    public RoomService() {}
    public RoomService(int serviceId, String serviceName, double price) {
        this.serviceId   = serviceId;
        this.serviceName = serviceName;
        this.price       = price;
    }

    public int    getServiceId()   { return serviceId; }
    public String getServiceName() { return serviceName; }
    public double getPrice()       { return price; }

    @Override public String toString() {
        return String.format("[%d] %-20s ₹%.0f", serviceId, serviceName, price);
    }
}
