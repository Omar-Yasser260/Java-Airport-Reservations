package javaproject;

public class BusinessSeat extends Seat {

    private boolean loungeAccess;

    public BusinessSeat() {
        this("UNASSIGNED", true);
    }

    public BusinessSeat(String seatNumber) {
        this(seatNumber, true);
    }

    public BusinessSeat(String seatNumber, boolean loungeAccess) {
        super(seatNumber);
        this.loungeAccess = loungeAccess;
    }

    public boolean hasLoungeAccess() { return loungeAccess; }
    public void setLoungeAccess(boolean loungeAccess) { this.loungeAccess = loungeAccess; }

    @Override
    public double getPriceMultiplier() { return 2.0; }

    @Override
    public String getSeatClass() { return "Business"; }
}
