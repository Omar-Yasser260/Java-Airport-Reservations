package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * PayHandler - runs when "Pay Now" is clicked on the Payment page.
 * Creates either a CreditCardPayment or CashPayment (polymorphism on Payment/Payable),
 * calls ReservationSystem.payBooking(), and catches PaymentFailedException / InvalidBookingException.
 */
public class PayHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private PaymentPane paymentPane;
    private Runnable onDataChanged;

    public PayHandler(ReservationSystem system, PaymentPane paymentPane, Runnable onDataChanged) {
        this.system = system;
        this.paymentPane = paymentPane;
        this.onDataChanged = onDataChanged;
    }

    @Override
    public void handle(ActionEvent e) {
        String idText = paymentPane.getBookingIdText().trim();
        if (idText.isEmpty()) {
            paymentPane.showError("Select or load a booking first.");
            return;
        }

        int bookingId;
        try {
            bookingId = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            paymentPane.showError("Booking ID must be a whole number.");
            return;
        }

        Payment payment;
        if (paymentPane.isCreditCardSelected()) {
            String card = paymentPane.getCardNumber().trim().replace(" ", "").replace("-", "");
            String holder = paymentPane.getHolderName().trim();
            if (holder.isEmpty()) {
                paymentPane.showError("Enter the cardholder name.");
                return;
            }
            payment = new CreditCardPayment(card, holder);
        } else {
            String cashText = paymentPane.getCashTenderedText().trim();
            if (cashText.isEmpty()) {
                paymentPane.showError("Enter the cash amount tendered.");
                return;
            }
            try {
                double tendered = Double.parseDouble(cashText);
                payment = new CashPayment(tendered);
            } catch (NumberFormatException ex) {
                paymentPane.showError("Cash amount must be a valid number.");
                return;
            }
        }

        try {
            system.payBooking(bookingId, payment);
            Booking updated = system.findBookingById(bookingId);
            paymentPane.refreshBookings(system.getBookings(), bookingId);

            String receipt = "Payment #" + payment.getPaymentId() + " approved for Booking #"
                    + bookingId + " ($" + String.format("%.2f", updated.calculateTotal()) + ").";
            if (payment instanceof CashPayment) {
                CashPayment cash = (CashPayment) payment;
                receipt += " Change due: $" + String.format("%.2f", cash.getChange()) + ".";
            }
            paymentPane.showMessage(receipt);

            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (AirlineException ex) {
            paymentPane.showError(ex.getMessage());
        }
    }
}
