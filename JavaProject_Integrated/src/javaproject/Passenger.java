package javaproject;

/**
 * Passenger - a person who books flights (Person 3).
 * Has an array of their bookings (aggregation).
 */
public class Passenger extends Person {

    private String passportNumber;
    private String nationality;
    private Booking[] bookings = new Booking[0];

    public Passenger() {
        super();
        this.passportNumber = "";
        this.nationality = "";
    }

    public Passenger(String name, String email, String phone,
                     String passportNumber, String nationality) {
        super(name, email, phone);
        this.passportNumber = passportNumber;
        this.nationality = nationality;
    }

    @Override
    public String getRole() {
        return "Passenger";
    }

    public void addBooking(Booking b) {
        Booking[] bigger = new Booking[bookings.length + 1];
        for (int i = 0; i < bookings.length; i++) {
            bigger[i] = bookings[i];
        }
        bigger[bookings.length] = b;
        bookings = bigger;
    }

    public Booking[] getBookings()      { return bookings; }
    public String getPassportNumber()   { return passportNumber; }
    public String getNationality()      { return nationality; }

    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }
    public void setNationality(String nationality)       { this.nationality = nationality; }
}
