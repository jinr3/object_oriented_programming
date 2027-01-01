/*
  A drink sold by the stall.
  Child class of MenuItem. Can have an optional extra charge for larger size.
 */

public class Drink extends MenuItem {
    //Attributes
    private double sizeSurcharge; //0 means no extra charge

    //Constructor
    public Drink(String code, String name, double basePrice, double sizeSurcharge) {
        super(code, name, basePrice);
        setSizeSurcharge(sizeSurcharge);
    }

    //setters and getters
    public double getSizeSurcharge() {
        return sizeSurcharge;
    }

    public void setSizeSurcharge(double sizeSurcharge) {
        if (sizeSurcharge < 0) {
            throw new IllegalArgumentException("Size surcharge cannot be negative.");
        }
        this.sizeSurcharge = sizeSurcharge;
    }

    //Methods
    /*
     * Adds the size surcharge to the base price.
     * Example: RM 2.30 with a RM 0.50 surcharge -> RM 2.80
     */
    @Override
    public double calculatePrice() {
        return Math.round((getBasePrice() + sizeSurcharge) * 100) / 100.0;
    }

    //ToFileString method
    //Format: DRINK,code,name,basePrice,sizeSurcharge
    //Example: DRINK,D01,Teh Tarik,2.30,0.50
    @Override
    public String toFileString() {
        return "DRINK," + super.toFileString() + "," + String.format("%.2f", sizeSurcharge);
    }

}
