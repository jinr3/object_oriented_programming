import java.util.ArrayList;

/*
 * Represents a customer's order for one table.
 * Creates and owns its OrderItem objects (composition).
 * Linked to a Payment once the customer has paid (association).
 */

public class Order {
    //Attributes
    private static int nextOrderId = 1; //static: shared by all orders so each order gets a unique ID
    private int orderId;
    private int tableNumber;
    private ArrayList<OrderItem> orderItems;
    private Payment payment; //null until the order is paid

    //Constructor
    public Order(int tableNumber) {
        if (tableNumber < 1) {
            throw new IllegalArgumentException("Table number must be at least 1.");
        }
        this.tableNumber = tableNumber;
        this.orderItems = new ArrayList<OrderItem>();
        this.orderId = nextOrderId;
        nextOrderId++;
    }

    //setters and getters
    //Called when the program starts, to continue from the last order ID saved in the file
    public static void setNextOrderId(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Order ID must be at least 1.");
        }
        nextOrderId = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    //Returns null if the order is not paid yet
    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be empty.");
        }
        this.payment = payment;
    }

    //Methods
    //Adds 1 unit of an item to the order
    public void addItem(MenuItem item) {
        addItem(item, 1);
    }

    /*
     * Adds an item with a quantity (method overloading).
     * If the item is already in the order, increase its quantity instead of adding a duplicate line.
     */
    public void addItem(MenuItem item, int quantity) {
        //The OrderItem constructor checks that the item and quantity are valid
        OrderItem newItem = new OrderItem(item, quantity);

        for (OrderItem orderItem : orderItems) {
            if (orderItem.getMenuItem().getCode().equals(item.getCode())) {
                orderItem.setQuantity(orderItem.getQuantity() + quantity);
                return;
            }
        }
        orderItems.add(newItem);
    }

    /*
     * Removes an item from the order by its code.
     * toUpperCase() is used because item codes are in uppercase, so f01 also matches F01.
     * Returns true if removed, false if the item is not in the order.
     */
    public boolean removeItem(String code) {
        for (int i = 0; i < orderItems.size(); i++) {
            if (orderItems.get(i).getMenuItem().getCode().equals(code.toUpperCase())) {
                orderItems.remove(i);
                return true;
            }
        }
        return false;
    }

    /*
     * Changes the quantity of an item in the order.
     * toUpperCase() is used because item codes are in uppercase, so f01 also matches F01.
     * Returns true if updated, false if the item is not in the order.
     * setQuantity() throws an exception if the quantity is less than 1.
     */
    public boolean updateQuantity(String code, int quantity) {
        for (OrderItem orderItem : orderItems) {
            if (orderItem.getMenuItem().getCode().equals(code.toUpperCase())) {
                orderItem.setQuantity(quantity);
                return true;
            }
        }
        return false;
    }

    /*
     * Calculates the total price by adding up all the subtotals.
     * Rounded to 2 decimal places because adding doubles is not exact (0.1 + 0.2 = 0.30000000000000004).
     */
    public double calculateTotal() {
        double total = 0;
        for (OrderItem orderItem : orderItems) {
            total += orderItem.calculateSubtotal();
        }
        return Math.round(total * 100) / 100.0;
    }

    //Checks if the order has no items
    public boolean isEmpty() {
        return orderItems.isEmpty();
    }

    //Builds the receipt as text, to be printed on the console
    public String generateReceipt() {
        String border = "============================================\n";
        String divider = "--------------------------------------------\n";

        String receipt = border;
        receipt += "                  RECEIPT\n";
        receipt += border;
        receipt += "Order ID : " + orderId + "\n";
        receipt += "Table No : " + tableNumber + "\n";
        receipt += divider;

        for (OrderItem orderItem : orderItems) {
            receipt += orderItem + "\n"; //calls toString() in OrderItem
        }

        receipt += divider;
        receipt += String.format("%-32s RM %8.2f\n", "TOTAL", calculateTotal());

        if (payment == null) {
            receipt += "Not paid yet\n";
        }
        else {
            //Polymorphism: cash, card and e-wallet each return different details
            receipt += payment.getPaymentDetails() + "\n";
        }
        receipt += border;
        return receipt;
    }

    //ToFileString method
    /*
     * Converts the order to one line of text to save in the order history file.
     * Format: orderId,tableNumber,items,total,payment details
     * Example: 12,5,F01 x 2 + D01 x 1,21.50,Paid by cash: RM 30.00 | Change: RM 8.50
     */
    public String toFileString() {
        String items = "";
        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem orderItem = orderItems.get(i);
            //Add a plus sign between items, but not before the first one
            if (i > 0) {
                items += " + ";
            }
            items += orderItem.getMenuItem().getCode() + " x " + orderItem.getQuantity();
        }

        String paymentText = "Not paid";
        if (payment != null) {
            paymentText = payment.getPaymentDetails();
        }

        return String.format("%d,%d,%s,%.2f,%s",
                orderId, tableNumber, items, calculateTotal(), paymentText);
    }

}