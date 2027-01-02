import java.util.ArrayList;

/*
 A set meal made up of other menu items, sold at a discount.
 Child class of MenuItem.
 */

public class SetMeal extends MenuItem {
    //Attributes
    private double discountPercent;    //Example: 10 means 10% off
    private ArrayList<MenuItem> items; //the food and drinks inside this set

    //Constructor
    public SetMeal(String code, String name, double discountPercent) {
        super(code, name, 0); //base price is 0 because the price comes from the items
        setDiscountPercent(discountPercent);
        items = new ArrayList<>(); //start with an empty set
    }

    //setters and getters
    public double getDiscountPercent() {
        return discountPercent;
    }

    //Discount must be from 0 to less than 100
    public void setDiscountPercent(double percent) {
        if (percent < 0 || percent >= 100) {
            throw new IllegalArgumentException("Discount must be from 0 to less than 100.");
        }
        this.discountPercent = percent;
    }

    //Methods
    //Puts one item into the set. A set cannot contain another set.
    public void addItem(MenuItem item) {
        if (item == null || item instanceof SetMeal) {
            throw new IllegalArgumentException("Only food or drinks can be added to a set.");
        }
        items.add(item);
    }

    //Returns true if the set has an item with this code
    public boolean containsItem(String code) {
        for (MenuItem item : items) {
            if (item.getCode().equalsIgnoreCase(code)) {
                return true;
            }
        }
        return false;
    }

    /*
     * Adds up the price of every item, then takes off the discount.
     * Example: RM 7.20 + RM 2.80 = RM 10.00, with 10% off -> RM 9.00
     */
    @Override
    public double calculatePrice() {
        double total = 0;
        for (MenuItem item : items) {
            total += item.calculatePrice(); //each item works out its own price (polymorphism)
        }
        double discount = total * discountPercent / 100;
        return Math.round((total - discount) * 100) / 100.0;
    }

    //ToFileString method
    //Format: SET,code,name,basePrice,discountPercent,itemCode,itemCode,...
    //Example: SET,S01,Breakfast Set,0.00,10.0,F01,D01
    @Override
    public String toFileString() {
        String line = "SET," + super.toFileString() + "," + discountPercent;
        for (MenuItem item : items) {
            line += "," + item.getCode(); //only save the code, not the whole item
        }
        return line;
    }

    //ToString method
    //Adds the names of the items under the normal menu line
    @Override
    public String toString() {
        String text = super.toString() + "\n     Includes:";
        for (MenuItem item : items) {
            text += " [" + item.getName() + "]";
        }
        return text;
    }

}