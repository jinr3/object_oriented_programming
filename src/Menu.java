import java.util.ArrayList;

/*
 The list of everything the stall sells (Food, Drink and SetMeal).
 */
public class Menu {

    private ArrayList<MenuItem> items;

    // Constructor: start with an empty menu
    public Menu() {
        items = new ArrayList<>();
    }

    // Add a menu item. Stops with an error if the item is invalid or the code is taken.
    public void addItem(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Invalid item.");
        }
        if (findItem(item.getCode()) != null) {
            throw new IllegalArgumentException("Item code already exists.");
        }
        items.add(item);
    }

    // Remove a menu item. Returns false if not found or used in a set meal.
    public boolean removeItem(String code) {
        MenuItem item = findItem(code);
        if (item == null || isUsedInSet(code)) {
            return false;
        }
        items.remove(item);
        return true;
    }

    // Find an item using its code. Returns null if not found.
    public MenuItem findItem(String code) {
        for (MenuItem item : items) {
            if (item.getCode().equalsIgnoreCase(code)) {
                return item;
            }
        }
        return null;
    }

    // Check whether an item is used in a SetMeal
    public boolean isUsedInSet(String code) {
        for (MenuItem item : items) {
            if (item instanceof SetMeal) {
                SetMeal meal = (SetMeal) item;
                if (meal.containsItem(code)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Return a copy of the list, so other classes cannot change the real one
    public ArrayList<MenuItem> getItems() {
        return new ArrayList<>(items);
    }

    // The whole menu as a table with column headings
    @Override
    public String toString() {
        if (items.isEmpty()) {
            return "The menu is empty.";
        }

        String line = "----------------------------------------------------\n";

        // StringBuilder joins many pieces of text together
        StringBuilder result = new StringBuilder();
        result.append("\n=============== FOOD ORDERING MENU =================\n");
        result.append(String.format("%-10s %-28s %12s%n", "CODE", "NAME", "PRICE (RM)"));
        result.append(line);

        for (MenuItem item : items) {
            result.append(String.format("%-10s %-28s %12.2f%n",
                    item.getCode(), item.getName(), item.calculatePrice()));
        }

        result.append(line);
        return result.toString();
    }
}