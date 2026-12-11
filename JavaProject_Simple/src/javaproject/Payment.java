package javaproject;

public abstract class Payment implements Payable {

    private static int nextId = 1;

    private int paymentId;
    private double amount;
    private boolean paid;
    private boolean refunded;

    public Payment() {
        this.paymentId = nextId;
        nextId++;
        this.amount = 0;
        this.paid = false;
        this.refunded = false;
    }

    @Override
    public abstract boolean processPayment(double amount);

    protected void markPaid(double amount) {
        this.amount = amount;
        this.paid = true;
    }

    @Override
    public boolean refund() {
        if (!paid || refunded) {
            return false;
        }
        refunded = true;
        return true;
    }

    public int getPaymentId()  { return paymentId; }
    public double getAmount()  { return amount; }
    public boolean isPaid()    { return paid; }
    public boolean isRefunded(){ return refunded; }
}
