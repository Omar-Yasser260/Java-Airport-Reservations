package javaproject;

/**
 * CashPayment - pay with cash (Person 3).
 * The payment is valid only if the cash given is enough.
 */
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

    /** Change to give back (not stored: computed when needed). */
    public double getChange() {
        return amountTendered - getAmount();
    }
}
