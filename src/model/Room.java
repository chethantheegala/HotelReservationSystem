package model;

/**
 * Abstract base class for all room types.
 * Demonstrates: Abstraction + Inheritance
 */
public abstract class Room {

    private String roomNumber;
    private int    floor;
    private String status;  // AVAILABLE, OCCUPIED, MAINTENANCE
    private int    typeId;
    private String typeName;

    public Room(String roomNumber, int floor, String status, int typeId, String typeName) {
        this.roomNumber = roomNumber;
        this.floor      = floor;
        this.status     = status;
        this.typeId     = typeId;
        this.typeName   = typeName;
    }

    // Abstract methods — each subclass must define its price and occupancy
    public abstract double getPricePerNight();
    public abstract int    getMaxOccupancy();
    public abstract String getRoomDescription();

    // Calculate total stay cost (used in billing)
    public double calculateStayCost(int nights) {
        return getPricePerNight() * nights;
    }

    // Getters and Setters (Encapsulation)
    public String getRoomNumber()  { return roomNumber; }
    public int    getFloor()       { return floor; }
    public String getStatus()      { return status; }
    public int    getTypeId()      { return typeId; }
    public String getTypeName()    { return typeName; }

    public void setStatus(String status) {
        if (status.equals("AVAILABLE") || status.equals("OCCUPIED") || status.equals("MAINTENANCE"))
            this.status = status;
        else
            throw new IllegalArgumentException("Invalid status: " + status);
    }

    public boolean isAvailable() {
        return "AVAILABLE".equals(this.status);
    }

    @Override
    public String toString() {
        return String.format("Room %-5s | %-9s | Floor %d | ₹%.0f/night | %s",
            roomNumber, typeName, floor, getPricePerNight(), status);
    }
}
