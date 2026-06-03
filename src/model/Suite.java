package model;

// ─── Suite ────────────────────────────────────────────────────────────────────
public class Suite extends Room {

    private static final double PRICE         = 9000.00;
    private static final int    MAX_OCCUPANCY = 4;

    public Suite(String roomNumber, int floor, String status) {
        super(roomNumber, floor, status, 3, "SUITE");
    }

    @Override public double getPricePerNight()   { return PRICE; }
    @Override public int    getMaxOccupancy()     { return MAX_OCCUPANCY; }
    @Override public String getRoomDescription()  {
        return "Luxury suite with separate living area, Jacuzzi, butler service, and panoramic view.";
    }
}
