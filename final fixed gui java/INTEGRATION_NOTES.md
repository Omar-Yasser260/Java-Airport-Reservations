# JavaProject_Integrated

Full integrated version of the Airline Reservation System (all 5 parts together).
The original `JavaProject/` folder is left untouched.

**Run in NetBeans:** open this folder as a project -> Run (main class: `javaproject.AirlineApp`).
Console tests: right-click `Main.java` or `BookingDemo.java` -> Run File.

## Changes made during integration (by Ahmed Hany, Person 4)

| File | Change |
|---|---|
| `SortUtil.java` | Added (was missing from Person 1). |
| `Flight.java` | Added the no-arg constructor `Flight()` required by the brief. |
| `Person`, `Passenger`, `Agent`, `Payable`, `Payment`, `CreditCardPayment`, `CashPayment` | Were empty templates in the repo. Implemented following section 5 of the brief. **Moataz: please review / replace with your version.** |
| `SampleData.java`, `Main.java` | `InternationalFlight` arguments fixed to `(..., seats, visaRequired, customsFee)` to match Belal's constructor. |
| `BookingDemo.java` | Updated old stub constructors to the real `DomesticFlight` and `Passenger` constructors. |
| `nbproject/project.properties` | Main class changed from `JavaProject` (Hello World template) to `AirlineApp`. |

## Test results
- All 38 files compile (JDK 27 + JavaFX).
- `Main`: all 4 exceptions caught correctly, payments, cancel/refund, 5-thread race -> exactly 1 winner.
- `BookingDemo`: 10 passengers racing for seat 1A -> 1 winner, 11 bookings total.
- `AirlineApp`: window starts with no errors.
