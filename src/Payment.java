//Payment as Superclass for CardPayment, CashPayment and EWalletPayment.

public class Payment {
    //attributes
    private double amount;

    //constructor
    public Payment(double amount) {
        this.amount = amount;
    }

    //setters and getters
    public double getAmount() {
        return amount;
    }

    //Method
    public boolean processPayment() {
        return amount > 0;
    }

    //toString method
    public String getPaymentDetails() {
        return String.format("Amount paid: RM %.2f", amount);
    }
}
