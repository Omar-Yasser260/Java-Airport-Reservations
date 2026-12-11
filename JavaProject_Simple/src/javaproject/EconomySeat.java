package javaproject;

public class EconomySeat extends Seat {

    public EconomySeat() {
        super();
    }

    public EconomySeat(String seatNumber) {
        super(seatNumber);
    }

    @Override
    public double getPriceMultiplier() {
        return 1.0;
    }

    @Override
    public String getSeatClass() {
        return "Economy";
    }
}
