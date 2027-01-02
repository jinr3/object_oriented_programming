/* 
 * Represents a payment made by e-wallet.
 * Inherits from the Payment class.
 */

public class EWalletPayment extends Payment {
    //Attributes
    private String provider; //Example: GrabPay, Touch n Go, MAE
    private String phoneNumber;

   //Constructor
    public EWalletPayment(double amount, String provider, String phoneNumber) {
        super(amount);
        this.provider = provider;
        this.phoneNumber = phoneNumber;
    }

    //setters and getters
    public String getProvider() {
        return provider;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    //Methods
    @Override
    public boolean processPayment() {
        // 01\\d{8,9} means 01 followed by 8 or 9 more digits
        return super.processPayment() && phoneNumber.matches("01\\d{8,9}");
    }

    //ToString method
    @Override
    public String getPaymentDetails() {
        return String.format("Paid by %s: RM %.2f", provider, getAmount());
    }

}
