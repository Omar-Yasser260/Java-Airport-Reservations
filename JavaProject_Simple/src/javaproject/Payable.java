package javaproject;

/** Interface representing anything that can be paid and refunded. */
public interface Payable {
    boolean processPayment(double amount);
    boolean refund();
}
