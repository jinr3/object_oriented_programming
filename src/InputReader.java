
import java.util.Scanner;

/*
 * Functions for reading input from the user. Keeps asking until the user enters valid input. 
 * Used by the MenuManager and OrderManager classes to read input from the user, ensuring user input is valid and preventing the program from crashing due to invalid input.
 */
public class InputReader {
    //Attributes
    private Scanner scanner;
 
    //Constructor
    public InputReader() {
        scanner = new Scanner(System.in);
    }
 
    //Methods
    /*
     * Reads an integer from the user.
     * Loop until the user enters a valid integer. If the user enters invalid input, an error message is displayed and the user is inputed to enter the input again.
     */
    public int readInt(String input) {
        while (true) {
            try {
                return Integer.parseInt(readText(input));
            } 
            catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
 
    /*
     * Read a double from the user.
     * Loop until the user enters a valid double. If the user enters invalid input, an error message is displayed and the user is inputed to enter the input again.
     */
    public double readDouble(String input) {
        while (true) {
            try {
                double value = Double.parseDouble(readText(input));
                // parseDouble also accepts "NaN" and "Infinity", so reject them
                if (!Double.isNaN(value) && !Double.isInfinite(value)) {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
  
        }
    }
 
    /*
     * Reads a String input from the user.
     * Loop until the user enters something that is not empty.
     */
    public String readText(String input) {
        System.out.print(input);
        String text = scanner.nextLine().trim();
        //trim() removes whitespace from the start and end of the string, so that if the user enters only whitespace, it will be considered empty.
        while (text.isEmpty()) {
            System.out.println("Input cannot be empty.");
            System.out.print(input);
            text = scanner.nextLine().trim();
        }
        return text;
    }
 
    /*
     *Reads an item name input from the user.
     *Loop if the user enters a name that contains a comma because the menu items are stored in a CSV file, and a comma would break the format of the file.
     */
    public String readItemName() {
        String name = readText("Enter item name: ");
        while (name.contains(",")) {
            System.out.println("Name cannot contain a comma.");
            name = readText("Enter item name: ");
        }
        return name;
    }
 
    /*
     *Reads a price input from the user.
     *Loop until the user enters a price above 0.
     */
    public double readPrice(String input) {
        double price = readDouble(input);
        while (price <= 0) {
            System.out.println("Price must be more than 0.");
            price = readDouble(input);
        }
        return price;
    }
 
    /*
     *Surcharge is additional cost for larger sizes of food or drinks.
     *Reads a surcharge input from the user.
     *Loop if the user enters a negative surcharge.
     */
    public double readSurcharge() {
        double surcharge = readDouble("Enter size surcharge (0 if none): RM ");
        while (surcharge < 0) {
            System.out.println("Surcharge cannot be negative.");
            surcharge = readDouble("Enter size surcharge (0 if none): RM ");
        }
        return surcharge;
    }
 
    /*
     * Reads a percentage input from the user.
     * Loop until the user enters a percentage from 0 to below 100.
     */
    public double readPercent(String input) {
        double percent = readDouble(input);
        while (percent < 0 || percent >= 100) {
            System.out.println("Percentage must be from 0 to less than 100.");
            percent = readDouble(input);
        }
        return percent;
    }
}