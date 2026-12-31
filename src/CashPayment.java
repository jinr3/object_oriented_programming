/*
 * Represents a payment made by cash.
 * Inherits from the Payment class.
 */

public class CashPayment extends Payment {
    //Attributes
    private double cashReceived;

    //Constructor
    public CashPayment(double amount, double cashReceived) {
        super(amount);
        this.cashReceived = cashReceived;
    }

    //setters and getters
    public double getCashReceived() {
        return cashReceived;
    }

    //Methods
    public double calculateChange() {
        return cashReceived - getAmount();
    }

    @Override
    public boolean processPayment() {
        return super.processPayment() && cashReceived >= getAmount();
    }

    //ToString method
    @Override
    public String getPaymentDetails() {
        return String.format("Paid by cash: RM %.2f | Change: RM %.2f",
            cashReceived, calculateChange());
    }

}
