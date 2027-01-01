/*
 * Represents one line of an order: a menu item and the quantity ordered.
 * Created and owned by an Order object (composition).
 */

public class OrderItem {
    //Attributes
    private MenuItem menuItem;
    private int quantity;

    //Constructor
    public OrderItem(MenuItem menuItem, int quantity) {
        if (menuItem == null) {
            throw new IllegalArgumentException("Menu item cannot be empty.");
        }
        this.menuItem = menuItem;
        setQuantity(quantity); //use the setter so the quantity is also checked
    }

    //setters and getters
    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    //Quantity must be at least 1
    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    //Methods
    /*
     * Calculates the price of this line, rounded to 2 decimal places.
     * Rounding: multiply by 100, Math.round() to the nearest whole number, then divide by 100.0.
     * Example: 7.505 -> 750.5 -> 751 -> 7.51
     * Polymorphism: calculatePrice() runs the Food, Drink or SetMeal version depending on the item.
     */
    public double calculateSubtotal() {
        double subtotal = menuItem.calculatePrice() * quantity;
        return Math.round(subtotal * 100) / 100.0;
    }

    //ToString method
    //%-27s pads the name to 27 characters so the prices line up on the receipt
    @Override
    public String toString() {
        return String.format("%2d x %-27s RM %8.2f",
                quantity, menuItem.getName(), calculateSubtotal());
    }

}