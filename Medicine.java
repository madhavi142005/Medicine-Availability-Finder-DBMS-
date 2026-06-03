package medicineavailabilityfinder;

public class Medicine {

    private int    id;
    private String name;
    private String category;
    private String manufacturer;
    private double price;
    private int    quantity;
    private String expiryDate;
    private String description;

    public Medicine() {}

    public Medicine(int id, String name, String category, String manufacturer,
                    double price, int quantity, String expiryDate, String description) {
        this.id           = id;
        this.name         = name;
        this.category     = category;
        this.manufacturer = manufacturer;
        this.price        = price;
        this.quantity     = quantity;
        this.expiryDate   = expiryDate;
        this.description  = description;
    }

    public int    getId()           { return id; }
    public String getName()         { return name; }
    public String getCategory()     { return category; }
    public String getManufacturer() { return manufacturer; }
    public double getPrice()        { return price; }
    public int    getQuantity()     { return quantity; }
    public String getExpiryDate()   { return expiryDate; }
    public String getDescription()  { return description; }

    public void setId(int id)               { this.id = id; }
    public void setName(String name)        { this.name = name; }
    public void setCategory(String c)       { this.category = c; }
    public void setManufacturer(String m)   { this.manufacturer = m; }
    public void setPrice(double price)      { this.price = price; }
    public void setQuantity(int quantity)   { this.quantity = quantity; }
    public void setExpiryDate(String date)  { this.expiryDate = date; }
    public void setDescription(String desc) { this.description = desc; }

    @Override
    public String toString() {
        return name + " (" + category + ") - Rs." + price;
    }
}