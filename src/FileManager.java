import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/*
 Saves data into text files and reads it back,
 so the menu and orders are still there after the program closes.
 */

public class FileManager {
    //Attributes (static final = one shared value that never changes)
    private static final String MENU_FILE = "menu.txt";
    private static final String ORDER_FILE = "orders.txt";
    //The first row of each file, describing what each column holds
    private static final String MENU_HEADER =
            "TYPE,CODE,NAME,BASE_PRICE,PROMO/SURCHARGE/DISCOUNT,SET_ITEM_CODES";
    //Change this to match the order of the values in Order.toFileString()
    private static final String ORDER_HEADER =
            "ORDER_ID,TABLE_NUMBER,ITEMS,TOTAL,PAYMENT";

    //Writes the whole menu into the menu file, one item per line (old contents are replaced)
    public void saveMenu(Menu menu) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MENU_FILE))) {
            writer.println(MENU_HEADER); //first row

            //Save food and drinks first...
            for (MenuItem item : menu.getItems()) {
                if (!(item instanceof SetMeal)) {
                    writer.println(item.toFileString());
                }
            }
            //...then set meals, so their items are already loaded when we read the file
            for (MenuItem item : menu.getItems()) {
                if (item instanceof SetMeal) {
                    writer.println(item.toFileString());
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save the menu: " + e.getMessage());
        }
    }

    //Reads the menu file and builds a Menu from it
    public Menu loadMenu() {
        Menu menu = new Menu();
        for (String line : readLines(MENU_FILE)) {
            if (line.startsWith("TYPE,")) {
                continue; //this is the heading row, not an item
            }
            try {
                addLineToMenu(line, menu);
            } catch (RuntimeException e) {
                //a damaged line should not crash the whole program
                System.out.println("Skipped bad menu line: " + line);
            }
        }
        return menu;
    }

    //Turns one line of text back into an object and adds it to the menu
    private void addLineToMenu(String line, Menu menu) {
        String[] parts = line.split(","); //cut the line at every comma
        String type = parts[0];
        String code = parts[1];
        String name = parts[2];
        double basePrice = Double.parseDouble(parts[3]); //text -> number
        double extra = Double.parseDouble(parts[4]);     //promo, surcharge or discount

        if (type.equals("FOOD")) {
            menu.addItem(new Food(code, name, basePrice, extra));
        } else if (type.equals("DRINK")) {
            menu.addItem(new Drink(code, name, basePrice, extra));
        } else if (type.equals("SET")) {
            SetMeal set = new SetMeal(code, name, extra);
            //everything from position 5 onwards is an item code
            for (int i = 5; i < parts.length; i++) {
                set.addItem(menu.findItem(parts[i]));
            }
            menu.addItem(set);
        } else {
            throw new IllegalArgumentException("Unknown item type.");
        }
    }

    //Adds one order to the end of the order file
    public void saveOrder(Order order) {
        //A missing file has length 0, so this is true for a new or empty file
        boolean needsHeader = new File(ORDER_FILE).length() == 0;

        //"true" means append: keep the old orders and add to the bottom
        try (PrintWriter writer = new PrintWriter(new FileWriter(ORDER_FILE, true))) {
            if (needsHeader) {
                writer.println(ORDER_HEADER); //written only once
            }
            writer.println(order.toFileString());
        } catch (IOException e) {
            System.out.println("Could not save the order: " + e.getMessage());
        }
    }

    //Returns every saved order as a line of text
    public ArrayList<String> loadOrderHistory() {
        ArrayList<String> orders = new ArrayList<>();
        for (String line : readLines(ORDER_FILE)) {
            if (!line.startsWith("ORDER_ID,")) { //leave out the heading row
                orders.add(line);
            }
        }
        return orders;
    }

    //Returns the biggest order ID saved so far, or 0 if there are no orders.
    //Assumes each order line starts with the ID, for example: 7,3,...
    public int loadLastOrderId() {
        int lastId = 0;
        for (String line : loadOrderHistory()) {
            try {
                int id = Integer.parseInt(line.split(",")[0].trim());
                if (id > lastId) {
                    lastId = id;
                }
            } catch (NumberFormatException e) {
                System.out.println("Skipped bad order line: " + line);
            }
        }
        return lastId;
    }

    //Helper: reads a text file into a list of lines
    private ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return lines; //first time running, nothing saved yet
        }
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }

}