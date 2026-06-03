package model;

// ─── Deluxe Room ──────────────────────────────────────────────────────────────
public class DeluxeRoom extends Room {

    private static final double PRICE         = 4500.00;
    private static final int    MAX_OCCUPANCY = 3;

    public DeluxeRoom(String roomNumber, int floor, String status) {
        super(roomNumber, floor, status, 2, "DELUXE");
    }

    @Override public double getPricePerNight()   { return PRICE; }
    @Override public int    getMaxOccupancy()     { return MAX_OCCUPANCY; }
    @Override public String getRoomDescription()  {
        return "Spacious room with city view, king bed, mini-bar, and premium toiletries.";
    }
}
