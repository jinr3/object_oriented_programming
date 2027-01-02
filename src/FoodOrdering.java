import java.util.ArrayList;
 
/*
 * Console interface of the mamak stall food ordering system.
 * Shows the menus and calls the other classes to do the work.
 */

public class FoodOrdering {
    //Password for admin:
    private static final String ADMIN_PIN = "1234";
    //Attributes
    private Menu menu;
    private FileManager fileManager;
    private InputReader input;
    
    /*
     *Constructor
     *Loads the menu and last order ID from files
     *Order.setNextOrderId is called to set the next order ID to be one more than the last order ID.
     */
    public FoodOrdering() {
        input = new InputReader();
        fileManager = new FileManager();
        menu = fileManager.loadMenu();
        Order.setNextOrderId(fileManager.loadLastOrderId() + 1);
    }
    
    //Methods is really long so I split this section with dashed lines.
    /*-----------------------Methods---------------------------- */

    /*
     * Main menu of the program.
     *Display the main menu and ask the user to choose between customer, admin, or exit.
     *If the user chooses customer, show the customer menu. 
     *If the user chooses admin, ask for the admin PIN and show the admin menu if the PIN is correct. 
     *If the user chooses exit, exit the program.
     */
    public void run() {
        int userin;
        do {
            System.out.println("\n===== MAMAK STALL ORDERING SYSTEM =====");
            System.out.println("1. Customer");
            System.out.println("2. Admin");
            System.out.println("0. Exit");
            userin = input.readInt("Enter input: ");
 
            switch (userin) {
                case 1:
                    showCustomerMenu();
                    break;
                case 2:
                    if (verifyPin()) {
                        showAdminMenu();
                    }
                    break;
                case 0:
                    System.out.println("Thank you, please come again!");
                    break;
                default:
                    System.out.println("Invalid input. Please try again.");
            }
        } while (userin != 0);
    }
 
    /*
     * --Customer Menu
     * Shows the customer menu and lets the customer view the menu, place an order, or go back to the main menu.
     */
    private void showCustomerMenu() {
        int userin;
        do {
            System.out.println("\n----- CUSTOMER -----");
            System.out.println("1. View menu");
            System.out.println("2. Place an order");
            System.out.println("0. Back");
            userin = input.readInt("Enter input: ");
 
            switch (userin) {
                case 1:
                    System.out.println(menu);
                    break;
                case 2:
                    takeOrder();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid input. Please try again.");
            }
        } while (userin != 0);
    }
 
    /*
     * TakeOrder() = lets the customer place an order.
     * Customer can add items, remove items, change quantity, view order, checkout, or cancel the order.
     * Customer must pay for the order on the spot. If payment fails,loop back to ORDER MENU so customer can try again or cancel the order.
     * Orders is only saved if the customer successfully checks out.
     */
    private void takeOrder() {
        //Customer has to enter table number before ordering, and it must be more than 0.
        int tableNumber = input.readInt("Enter table number: ");
        while (tableNumber <= 0) {
            System.out.println("Table number must be more than 0.");
            //readInt() to prevent invalud input like letters or whitespace.
            tableNumber = input.readInt("Enter table number: ");
        }
        
        //If valid table number, proceed to create an order and show the order menu.
        Order order = new Order(tableNumber);
        System.out.println(menu);
 
        int userin;
        do {
            System.out.println("\n----- ORDER (TABLE " + tableNumber + ") -----");
            System.out.println("1. Add item");
            System.out.println("2. Remove item");
            System.out.println("3. Change quantity");
            System.out.println("4. View order");
            System.out.println("5. Checkout");
            System.out.println("0. Cancel order");
            userin = input.readInt("Enter input: ");
 
            switch (userin) {
                case 1:
                    addToOrder(order);
                    break;
                case 2:
                    removeFromOrder(order);
                    break;
                case 3:
                    changeQuantity(order);
                    break;
                case 4:
                    System.out.println(order.generateReceipt());
                    break;
                case 5:
                    checkout(order);
                    break;
                case 0:
                    System.out.println("Order cancelled.");
                    break;
                default:
                    System.out.println("Invalid input. Please try again.");
            }
        //If payment failed, loop back to the order menu so the customer can try again or cancel the order.
        } while (userin != 0 && order.getPayment() == null);
    }
    
    //For customer to add order items
    private void addToOrder(Order order) {
        //Item codes are stored in uppercase in the menu, so convert input to Uppercase.
        //readText() to prevent invalid input like empty string or whitespace.
        String code = input.readText("Enter item code (e.g. F01): ").toUpperCase();
        MenuItem item = menu.findItem(code);

        //Loop if code is not found in the menu
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }
        
        //If item is found, proceed to ask for quantity. 
        //Quantity must be more than 0.
        int quantity = input.readInt("Enter quantity: ");
        if (quantity <= 0) {
            System.out.println("Quantity must be more than 0.");
            return;
        }
        //Limit the quantity so the number does not get too big
        if (quantity > 100) {
            System.out.println("Quantity cannot be more than 100.");
            return;
        }
        
        //Valid item and quantity, add to order and show confirmation message.
        order.addItem(item, quantity);
        System.out.println(quantity + " x " + item.getName() + " added.");
    }
    
    //For customer to remove order items
    private void removeFromOrder(Order order) {
        //Customer enters item code to remove from order. 
        //Convert to uppercase to match the menu item codes.
        System.out.println("Enter item code to remove (e.g. F01): ");
        String code = input.readText("Enter item code to remove: ").toUpperCase();
        if (order.removeItem(code)) {
            //If found, remove and show confirmation message.
            System.out.println("Item removed.");
        } 
        else { 
            //If not, show error message.
            System.out.println("That item is not in your order.");
        }
    }
    
    //For customer to change order item quantity
    private void changeQuantity(Order order) {
        //Customer enters item code to see if it is in the order. 
        //Convert to uppercase to match the menu item codes.
        String code = input.readText("Enter item code (e.g. F01): ").toUpperCase();
        //Receive new quantity input from user.
        // Quantity must be more than 0.
        int quantity = input.readInt("Enter new quantity: ");
        if (quantity <= 0) {
            System.out.println("Quantity must be more than 0.");
        } 
        else if (quantity > 100) {
            System.out.println("Quantity cannot be more than 100.");
        } 
        else if (order.updateQuantity(code, quantity)) {
            System.out.println("Quantity updated.");
        } 
        else {
        //If item code is not found in the order, show error message.
            System.out.println("That item is not in your order.");
        }
    }
 
    //For customer to checkout order and process payment
    private void checkout(Order order) {
        //Do not allow customer to checkout if order is empty.
        //If order is empty, show error message and return to order menu.
        if (order.isEmpty()) {
            System.out.println("Your order is empty. Please add an item first.");
            return;
        }
        
        /*
         *If there is items in the order, proceed to calculate total and show payment menu.
         
         *Round to 2 decimal places so the exact cash amount is accepted.

         *Round off by multiplying by 100, math.round() round off to nearest integer, then dividing by 100.0 to get back to double.

         *Example: 12.3456 * 100 = 1234.56, round to 1235, then divide by 100.0 = 12.35
        double total = Math.round(order.calculateTotal() * 100) / 100.0;
        */
        double total = Math.round(order.calculateTotal() * 100) / 100.0;
        System.out.printf("Total: RM %.2f%n", total);
        
        //Proceed to payment menu for customer to choose payment method and enter payment details.
        Payment payment = choosePayment(total);
        //Return if customer chooses to go back to order menu
        if (payment == null) {
            System.out.println("Payment cancelled.");
            return;
        }
 
       //Process payment depends on payment method.
       //If payment is successful, save the order to file and show receipt.
       //If payment fails, show error message and return to order menu so customer can try again
        if (payment.processPayment()) {
            order.setPayment(payment);
            System.out.println("Payment successful!");
            System.out.println(order.generateReceipt());
            fileManager.saveOrder(order);
        } 
        else {
            System.out.println("Payment failed. Please check the details and try again.");
        }
    }
 
    //For customer to choose Payment method and enter payment details
    //With cash, card or e-wallet payment options
    private Payment choosePayment(double total) {
        while (true) {
            System.out.println("\n----- PAYMENT -----");
            System.out.println("1. Cash");
            System.out.println("2. Credit card");
            System.out.println("3. E-wallet");
            System.out.println("0. Back");
            int choice = input.readInt("Enter input: ");
 
            switch (choice) {
                case 1:
                    //Customer enters amount. 
                    //If amount is less than total, payment will fail and customer will have to try again or cancel the order.
                    double cash = input.readDouble("Enter cash received: RM ");
                    //return if valid
                    return new CashPayment(total, cash);
                case 2:
                    //Customer enters card number. 
                    // If card number is not 16 digits, payment will fail and customer will have to try again or cancel the order.
                    String cardNumber = input.readText("Enter 16-digit card number: ");
                    //return if valid
                    return new CardPayment(total, cardNumber);
                case 3:
                    //Customer enters e-wallet provider and phone number. 
                    //If the phone number is not valid, payment will fail and customer will have to try again or cancel the order.
                    String provider = input.readText("Enter e-wallet provider: ");
                    String phone = input.readText("Enter phone number (e.g. 0123456789): ");
                    //return if valid
                    return new EWalletPayment(total, provider, phone);
                case 0:
                    return null;
                //Loop if customer enters invalid input and show error message.
                default:
                    System.out.println("Invalid input. Please try again.");
            }
        }
    }
 
    //Admin Menu Access
    // ****Verify admin PIN before showing the admin menu. 
    //Admin can view menu, add/edit/remove menu items, and view order history.
    private boolean verifyPin() {
        //Set attempt limit of 3.
        //If the admin enters the wrong PIN 3 times, show error message and return to main menu.
        //If the admin enters the correct PIN, return true to show the admin menu.
        for (int attemptsLeft = 2; attemptsLeft >= 0; attemptsLeft--) {
            String pin = input.readText("Enter admin PIN: ");
            if (pin.equals(ADMIN_PIN)) {
                return true;
            }
            System.out.println("Wrong PIN. Attempts left: " + attemptsLeft);
        }
        //If limit is reached, show error message and return false to go back to main menu.
        System.out.println("Limit reached. Closing program.");
        return false;
    }
 
    //--Admin Menu
    //For admin to view menu, add/edit/remove menu items, and view order history.
    private void showAdminMenu() {
        int userin;
        do {
            System.out.println("\n----- ADMIN -----");
            System.out.println("1. View menu");
            System.out.println("2. Add menu item");
            System.out.println("3. Edit menu item");
            System.out.println("4. Remove menu item");
            System.out.println("5. View order history");
            System.out.println("0. Back");
            userin = input.readInt("Enter input: ");
 
            switch (userin) {
                case 1:
                    System.out.println(menu);
                    break;
                case 2:
                    addMenuItem();
                    break;
                case 3:
                    editMenuItem();
                    break;
                case 4:
                    removeMenuItem();
                    break;
                case 5:
                    showOrderHistory();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid input. Please try again.");
            }
        } while (userin != 0);
    }
    
    //For admin to add menu items
    private void addMenuItem() {
        //Admin are allowed to add new food, drink, or set meal items to the menu.
        System.out.println("1. Food  2. Drink  3. Set meal");
        int type = input.readInt("Enter item type: ");
        //Loop if admin enters invalid input and show error message.
        while (type < 1 || type > 3) {
            System.out.println("Invalid item type.");
            return;
        }
        
        //Read item code and convert to uppercase to match the menu item codes.
        String code = input.readText("Enter item code (e.g. F01): ").toUpperCase();
        //Check if code meets the format of 1 letter with 2 digits.        
        //If not, show error message and return to admin menu.
        //Check if code is already used in the menu.
        //If the code is already used in the menu, show error message and return to admin menu.
        if (!code.matches("[A-Z]\\d{2}")) {
            System.out.println("Code must be 1 letter followed by 2 digits.");
            return;
        }
        if (menu.findItem(code) != null) {
            System.out.println("That code is already used.");
            return;
        }
        
        //Set name, price, surcharge, and discount for the new menu item.
        //If type 1, admin enter price and set promo discount
        //If type 2, admin enter price and set size surcharge
        //If type 3, admin call createSetMeal()
        System.out.println("Enter item name: ");
        String name = input.readItemName();
        MenuItem item;
        if (type == 1) {
            double price = input.readPrice("Enter base price: RM ");
            double promo = input.readPercent("Enter promo discount(%) [0 if none]: ");
            item = new Food(code, name, price, promo);
        } 
        else if (type == 2) {
            double price = input.readPrice("Enter base price: RM ");
            double surcharge = input.readSurcharge();
            item = new Drink(code, name, price, surcharge);
        } 
        else {
            item = createSetMeal(code, name);
            //Check if the set meal has at least 1 item. If not, show error message and return to admin menu.
            if (item == null) {
                System.out.println("A set meal needs at least 1 item. Nothing was added.");
                return;
            }
        }

        //If valid, add the new item to the menu and save the menu to file.
        //Return success message to admin.
        menu.addItem(item);
        fileManager.saveMenu(menu);
        System.out.println(name + " added to the menu.");
    }
 
    //For admin to create a set meal
    //Admin can add existing food or drink items in the menu to the set meal.
    private SetMeal createSetMeal(String code, String name) {
        //Admin enter set meal discount percentage.
        //Create a new SetMeal object with the code, name, and discount percentage.
        double promo = input.readPercent("Enter set discount(%) [0 if none]: ");
        SetMeal setMeal = new SetMeal(code, name, promo);

        //Insert itemCount to count how many items are added to the set meal. 
        //If itemCount is 0, return null to indicate that the set meal is invalid.
        int itemCount = 0;
        //Admin enters item codes to add to the set meal.
        //0 to Exit the loop and finish adding items to the set meal.
        String itemCode = input.readText("Enter code of an item in the set (0 to finish): ").toUpperCase();
        while (!itemCode.equals("0")) {
            //Find the item in the menu by code. If not found, show error message.
            //If found, check if it is a set meal. If it is, show error message because a set meal cannot contain another set meal.
            MenuItem item = menu.findItem(itemCode);
            if (item == null) {
                System.out.println("Item not found.");
            } 
            else if (item instanceof SetMeal) {
                System.out.println("A set meal cannot contain another set meal.");
            } 
            else {
                //If it is a valid food or drink item, add it to the set meal and show confirmation message.
                setMeal.addItem(item);
                itemCount++;
                System.out.println(item.getName() + " added to the set.");
            }

            itemCode = input.readText("Enter code of an item in the set (0 to finish : ").toUpperCase();
        }
      
        if (itemCount == 0) {
            return null;
        }

        //Process finished, return the set meal object to be added to the menu.
        return setMeal;
    }
    
    //For admin to edit menu items
    //Admin can edit the name, price, surcharge, and discount of existing menu items.
    private void editMenuItem() {
        //Admin enters item code to edit and convert to uppercase to match the menu item codes.
        String code = input.readText("Enter item code to edit: ").toUpperCase();
        //Find item in the menu by code. 
        //If not found, show error message and return to admin menu.
        MenuItem item = menu.findItem(code);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }
        
        //If found, display item details.
        //Prompt admin to enter new name, price, surcharge, and discount for the item depending on its type: Food, Drink, SetMeal.
        //Food changes name, price, and promo discount. 
        //Drink changes name, price, and size surcharge. 
        //SetMeal changes name and set discount.
        System.out.println("Editing: " + item);
        item.setName(input.readItemName());
 
        //Check the type of the item and prompt for the appropriate fields.
        if (item instanceof Food) {
            item.setBasePrice(input.readPrice("Enter new base price: RM "));
            //Cast item to a Food object to access the setPromoPercent() method which is only available in the Food class.
            ((Food) item).setPromoPercent(input.readPercent("Enter new promo discount (%): "));
        } 
        else if (item instanceof Drink) {
            item.setBasePrice(input.readPrice("Enter new base price: RM "));
            //Cast item to a Drink object to access the setSizeSurcharge() method which is only available in the Drink class.
            ((Drink) item).setSizeSurcharge(input.readSurcharge());
        } 
        else if (item instanceof SetMeal) {
            //Cast item to a SetMeal object to access the setDiscountPercent() method which is only available in the SetMeal class.
            ((SetMeal) item).setDiscountPercent(input.readPercent("Enter new set discount (%): "));
        }
        
        //Save the updated menu to file and show confirmation message.
        fileManager.saveMenu(menu);
        System.out.println("Item updated.");
    }
    
    //For admin to remove menu items
    //Admin cannot remove a menu item if it is part of a set meal.
    private void removeMenuItem() {
        //Admin enters item code to remove and convert to uppercase to match the menu item codes.
        String code = input.readText("Enter item code to remove: ").toUpperCase();
        //Check if the item is part of a set meal. If it is, show error message and return to admin menu.
        //If it is not, remove the item from the menu and save the menu to file.
        //If item not found, show error message.
        if (menu.isUsedInSet(code)) {
            System.out.println("This item is part of a set meal. Remove the set meal first.");
        } 
        else if (menu.removeItem(code)) {
            fileManager.saveMenu(menu);
            System.out.println("Item removed.");
        } 
        else {
            System.out.println("Item not found.");
        }
    }
    
    //For admin to view order history
    private void showOrderHistory() {
        //Load order history from file as ArrayList<String> and print line by line in loop
        //If empty, show message that there are no orders yet.
        ArrayList<String> orders = fileManager.loadOrderHistory();
        System.out.println("\n----- ORDER HISTORY -----");
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
        }
        for (String orderLine : orders) {
            System.out.println(orderLine);
        }
    }
}