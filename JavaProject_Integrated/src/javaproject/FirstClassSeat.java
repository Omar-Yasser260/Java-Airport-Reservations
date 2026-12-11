package javaproject;

/** First class seat. Price multiplier 3.5, optional private suite. */
public class FirstClassSeat extends Seat {

    private boolean privateSuite;

    public FirstClassSeat() {
        super();
        this.privateSuite = false;
    }

    public FirstClassSeat(String seatNumber) {
        this(seatNumber, false);
    }

    public FirstClassSeat(String seatNumber, boolean privateSuite) {
        super(seatNumber);
        this.privateSuite = privateSuite;
    }

    public boolean hasPrivateSuite() {
        return privateSuite;
    }

    public void setPrivateSuite(boolean privateSuite) {
        this.privateSuite = privateSuite;
    }

    @Override
    public double getPriceMultiplier() {
        return 3.5;
    }

    @Override
    public String getSeatClass() {
        return "First Class";
    }
}

