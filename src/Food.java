 /*
  A food item sold by the stall.
  Child class of MenuItem. Can have an optional promo discount.
 */

public class Food extends MenuItem {
    //Attributes
    private double promoPercent; //Example: 10 means 10% off, 0 means no promo

    //Constructor
    public Food(String code, String name, double basePrice, double promoPercent) {
        super(code, name, basePrice);
        setPromoPercent(promoPercent);
    }

    //setters and getters
    public double getPromoPercent() {
        return promoPercent;
    }

    //Promo must be from 0 to less than 100, or else food would be free!
    public void setPromoPercent(double promoPercent) {
        if (promoPercent < 0 || promoPercent >= 100) {
            throw new IllegalArgumentException("Promo must be from 0 to less than 100.");
        }
        this.promoPercent = promoPercent;
    }

    //Methods
    /*
     * Takes the promo discount off the base price.
     * Rounded to 2 decimal places so the price on the menu is the same as the price charged.
     * Example: RM 8.00 with 10% off -> 8.00 - 0.80 = RM 7.20
     */
    @Override
    public double calculatePrice() {
        double discount = getBasePrice() * promoPercent / 100;
        return Math.round((getBasePrice() - discount) * 100) / 100.0;
    }

    //ToFileString method
    //Format: FOOD,code,name,basePrice,promoPercent
    //Example: FOOD,F02,Nasi Goreng,8.00,10.0
    @Override
    public String toFileString() {
        return "FOOD," + super.toFileString() + "," + promoPercent;
    }

    //ToString method
    //Adds the promo to the end of the line, only if there is one
    @Override
    public String toString() {
        if (promoPercent > 0) {
            return super.toString() + String.format(" (%.1f%% off)", promoPercent);
        }
        return super.toString();
    }

}
