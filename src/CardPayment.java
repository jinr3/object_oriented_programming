/*
 * Represents a payment made by credit card.
 * Inherits from the Payment class.
 */ 

public class CardPayment extends Payment {
    //Attributes
    private String cardNumber;

    //Constructor
    public CardPayment(double amount, String cardNumber) {
        super(amount);
        this.cardNumber = cardNumber;
    }

    //setters and getters
    public String getCardNumber() {
        return cardNumber;
    }

    //Methods
    private String getLastFourDigits() {
        return cardNumber.substring(cardNumber.length() - 4); 
        // 16 - 4 = 12, so it will return the last 4 digits of the card number 
    }

    @Override
    public boolean processPayment() {
        // \\d{16} means exactly 16 digits
        return super.processPayment() && cardNumber.matches("\\d{16}");
    }

    //ToString method
    @Override
     public String getPaymentDetails() {
        return String.format("Paid by credit card (ending %s): RM %.2f",
                getLastFourDigits(), getAmount());
    }

}