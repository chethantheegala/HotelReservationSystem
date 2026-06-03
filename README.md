# 🏨 Hotel Reservation System
### Core Java · JDBC · MySQL · OOP Principles

---

## Project Structure

```
HotelReservationSystem/
├── db/
│   └── schema.sql                    ← Run this first in MySQL
└── src/
    ├── db/
    │   └── DBConnection.java         ← Singleton JDBC connection
    ├── model/
    │   ├── Room.java                 ← Abstract base class
    │   ├── StandardRoom.java         ← Subclass (₹2500/night)
    │   ├── DeluxeRoom.java           ← Subclass (₹4500/night)
    │   ├── Suite.java                ← Subclass (₹9000/night)
    │   └── Guest.java / Staff.java / Reservation.java / Bill.java / RoomService.java
    ├── dao/
    │   ├── Separate DAO interface files
    │   └── Separate DAO implementation files
    ├── service/
    │   └── HotelService.java         ← Business logic + transaction management
    ├── util/
    │   └── ConsoleHelper.java        ← Input/output utilities
    └── main/
        └── HotelReservationSystem.java ← Entry point
```

---

## OOP Principles Applied

| Principle | Where |
|---|---|
| **Abstraction** | `Room` is abstract — forces subclasses to define `getPricePerNight()`, `getMaxOccupancy()`, `getRoomDescription()` |
| **Inheritance** | `StandardRoom`, `DeluxeRoom`, `Suite` all extend `Room` |
| **Polymorphism** | `room.calculateStayCost()` and `room.getPricePerNight()` behave differently per subclass. `mapRoom()` returns the correct subclass based on DB type |
| **Encapsulation** | All model fields are private with getters/setters. Validation inside setters (e.g. `setStatus`) |

---

## Database Tables

| Table | Purpose |
|---|---|
| `room_types` | Price and occupancy per room category |
| `rooms` | Individual rooms with real-time status |
| `guests` | Guest profiles |
| `staff` | Receptionist / Manager / Housekeeping |
| `reservations` | Bookings with check-in/check-out dates |
| `room_services` | Available services (breakfast, laundry, spa…) |
| `service_orders` | Services ordered during a stay |
| `bills` | Final bill per reservation with GST |

---

## Key JDBC Patterns Used

- **`PreparedStatement`** — all queries parameterised (SQL injection-safe)
- **`Statement.RETURN_GENERATED_KEYS`** — retrieve auto-increment IDs after INSERT
- **`conn.setAutoCommit(false)` + `commit()` / `rollback()`** — used in `bookRoom()` and `checkOut()` for atomic multi-step operations
- **Date-range availability query** — `NOT EXISTS` subquery prevents double bookings
- **Singleton `DBConnection`** — one shared connection throughout the app

---

## Setup Instructions

### Prerequisites
- JDK 11+
- MySQL 8.0+
- `mysql-connector-java-8.x.x.jar`

### Steps

```bash
# 1. Create the database
mysql -u root -p < db/schema.sql

# 2. Set your credentials in DBConnection.java
#    private static final String PASSWORD = "your_password";

# 3. Compile (from project root)
javac -cp .:mysql-connector-java.jar src/**/*.java -d out/

# 4. Run
java -cp out:mysql-connector-java.jar main.HotelReservationSystem
```

---

## Console Flow

```
══════════════════════════════════════════════════
  MAIN MENU
══════════════════════════════════════════════════
  1. Search Available Rooms
  2. Register New Guest
  3. Book a Room
  4. Check In
  5. Order Room Service
  6. Check Out & Generate Bill
  7. Cancel Reservation
  8. View All Rooms
  9. View Active Reservations
  10. View Guest History
  0. Exit

  ╔══════════════════════════════════════╗
  ║        HOTEL RESERVATION BILL        ║
  ╠══════════════════════════════════════╣
  ║  Reservation # : 3                   ║
  ║  Room Charges  : ₹13500.00           ║
  ║  Service Chrgs : ₹1750.00            ║
  ║  GST (18%)     : ₹2745.00            ║
  ╠══════════════════════════════════════╣
  ║  TOTAL         : ₹17995.00           ║
  ║  Payment       : UPI                 ║
  ║  Status        : PAID                ║
  ╚══════════════════════════════════════╝
```

---

## Future Enhancements

- [ ] Staff login with SHA-256 password verification
- [ ] Custom exceptions (`RoomNotAvailableException`, `GuestNotFoundException`)
- [ ] Connection pooling with HikariCP
- [ ] Export bill as PDF using iText
- [ ] JavaFX or Swing GUI layer

---

*Built with Core Java · JDBC · MySQL · OOP — no frameworks.*
