package model;

// ─── Standard Room ────────────────────────────────────────────────────────────
public class StandardRoom extends Room {

    private static final double PRICE         = 2500.00;
    private static final int    MAX_OCCUPANCY = 2;

    public StandardRoom(String roomNumber, int floor, String status) {
        super(roomNumber, floor, status, 1, "STANDARD");
    }

    @Override public double getPricePerNight()   { return PRICE; }
    @Override public int    getMaxOccupancy()     { return MAX_OCCUPANCY; }
    @Override public String getRoomDescription()  {
        return "Comfortable room with AC, TV, and basic amenities. Ideal for solo or couple stays.";
    }
}
