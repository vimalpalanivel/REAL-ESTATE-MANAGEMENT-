public class Listing {
    private int id;
    private String location;
    private long price;
    private int area;
    private PropertyType type;
    private boolean active = true; // false = deleted (lazy deletion)

    public Listing(int id, String location, long price, int area, PropertyType type) {
        this.id = id;
        this.location = location;
        this.price = price;
        this.area = area;
        this.type = type;
    }

    public int getId() { return id; }
    public String getLocation() { return location; }
    public long getPrice() { return price; }
    public int getArea() { return area; }
    public PropertyType getType() { return type; }
    public boolean isActive() { return active; }

    public void setPrice(long price) { this.price = price; }
    public void setArea(int area) { this.area = area; }
    public void setType(PropertyType type) { this.type = type; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return id + " | " + location + " | Rs." + price + " | " + area + " sqft | " + type;
    }
}