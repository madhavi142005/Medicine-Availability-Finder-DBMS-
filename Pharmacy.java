package medicineavailabilityfinder;

public class Pharmacy {

    private int    id;
    private String name;
    private String address;
    private String phone;
    private String area;
    private String openHours;

    public Pharmacy() {}

    public Pharmacy(int id, String name, String address,
                    String phone, String area, String openHours) {
        this.id        = id;
        this.name      = name;
        this.address   = address;
        this.phone     = phone;
        this.area      = area;
        this.openHours = openHours;
    }

    public int    getId()        { return id; }
    public String getName()      { return name; }
    public String getAddress()   { return address; }
    public String getPhone()     { return phone; }
    public String getArea()      { return area; }
    public String getOpenHours() { return openHours; }

    public void setId(int id)              { this.id = id; }
    public void setName(String name)       { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone)     { this.phone = phone; }
    public void setArea(String area)       { this.area = area; }
    public void setOpenHours(String hours) { this.openHours = hours; }

    @Override
    public String toString() {
        return name + " | " + area + " | " + phone;
    }
}