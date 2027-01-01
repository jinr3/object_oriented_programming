/*
 One item sold by the stall. It can be a food, a drink or a set meal.
 Parent class of Food, Drink and SetMeal.
*/

public abstract class MenuItem {
    //Attributes
    private String code; 
    private String name;
    private double basePrice;

    //Constructor
    public MenuItem(String code, String name, double basePrice) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Item code cannot be empty.");
        }
        this.code = code.trim().toUpperCase();
        setName(name); //use the setters so the values are also checked
        setBasePrice(basePrice);
    }

    //setters and getters
    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    //Name cannot be empty or contain a comma
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("Item name cannot contain a comma.");
        }
        this.name = name.trim();
    }

    public double getBasePrice() {
        return basePrice;
    }

    //Price cannot be negative. 0 is allowed because SetMeal has no base price of its own.
    public void setBasePrice(double basePrice) {
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        this.basePrice = basePrice;
    }

    //Methods
    //Returns the final price of 1 unit. Each subclass calculates it in its own way (method overriding).
    public abstract double calculatePrice();

    //ToFileString method
    //Returns the shared details as text for the menu file. Each subclass adds its type and its own details.
    //Example: F01,Roti Canai,1.80
    public String toFileString() {
        return String.format("%s,%s,%.2f", code, name, basePrice);
    }

    //ToString method
    //Returns the item as one line of the menu: code, name and price.
    @Override
    public String toString() {
        return String.format("%-4s %-27s RM %8.2f", code, name, calculatePrice());
    }

}
