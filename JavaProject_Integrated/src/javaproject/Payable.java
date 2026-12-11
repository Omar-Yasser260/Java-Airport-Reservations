package javaproject;

/**
 * Payable - anything that can be paid and refunded (Person 3).
 * Interface = a capability (weak is-a): a Payment "can be paid".
 */
public interface Payable {

    boolean processPayment(double amount);

    boolean refund();
}
