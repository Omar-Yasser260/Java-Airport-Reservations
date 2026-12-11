package javaproject;

public class CashPayment extends Payment {

    private double amountTendered;

    public CashPayment() {
        this(0);
    }

    public CashPayment(double amountTendered) {
        super();
        this.amountTendered = amountTendered;
    }

    @Override
    public boolean processPayment(double amount) {
        if (amountTendered < amount) {
            return false;
        }
        markPaid(amount);
        return true;
    }

    public double getAmountTendered() { return amountTendered; }

    /** Computed on demand (no derived data stored). */
    public double getChange() {
        return amountTendered - getAmount();
    }
}
