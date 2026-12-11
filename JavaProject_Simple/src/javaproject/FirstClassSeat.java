package javaproject;

public class FirstClassSeat extends Seat {

    private boolean privateSuite;

    public FirstClassSeat() {
        this("UNASSIGNED", true);
    }

    public FirstClassSeat(String seatNumber) {
        this(seatNumber, true);
    }

    public FirstClassSeat(String seatNumber, boolean privateSuite) {
        super(seatNumber);
        this.privateSuite = privateSuite;
    }

    public boolean hasPrivateSuite() { return privateSuite; }
    public void setPrivateSuite(boolean privateSuite) { this.privateSuite = privateSuite; }

    @Override
    public double getPriceMultiplier() { return 3.5; }

    @Override
    public String getSeatClass() { return "First Class"; }
}
