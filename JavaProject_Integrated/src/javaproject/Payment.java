package javaproject;

import java.time.LocalDateTime;

/**
 * Payment - abstract superclass of all payment methods (Person 3).
 * Implements the Payable interface. Each subclass decides how
 * processPayment() works (polymorphism).
 */
public abstract class Payment implements Payable {

    private static int nextId = 1;

    private int paymentId;
    private double amount;
    private LocalDateTime paidAt;     // null until the payment succeeds
    private boolean refunded;

    public Payment() {
        this.paymentId = nextId;
        nextId++;
        this.amount = 0;
        this.paidAt = null;
        this.refunded = false;
    }

    @Override
    public abstract boolean processPayment(double amount);

    /** Called by subclasses when the payment succeeds. */
    protected void markPaid(double amount) {
        this.amount = amount;
        this.paidAt = LocalDateTime.now();
    }

    @Override
    public boolean refund() {
        if (paidAt == null || refunded) {
            return false;      // nothing to refund
        }
        refunded = true;
        return true;
    }

    public int getPaymentId()        { return paymentId; }
    public double getAmount()        { return amount; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public boolean isRefunded()      { return refunded; }
}
