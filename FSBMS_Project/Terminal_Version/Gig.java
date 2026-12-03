public class Gig extends ServiceEntity {
    private String category;
    private double price;
    private int deliveryDays;
    private String freelancerId;
    private String freelancerName;

    public Gig(String id, String title, String category, double price,
               int deliveryDays, String freelancerId, String freelancerName) {
        super(id, title);
        this.category = category;
        this.price = price;
        this.deliveryDays = deliveryDays;
        this.freelancerId = freelancerId;
        this.freelancerName = freelancerName;
    }

    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getDeliveryDays() { return deliveryDays; }
    public String getFreelancerId() { return freelancerId; }
    public String getFreelancerName() { return freelancerName; }

    public void setCategory(String category) { this.category = category; }

    public void setPrice(double price) {
        if (price > 0) {
            this.price = price;
        } else {
            System.out.println("Price must be greater than 0.");
        }
    }

    public void setDeliveryDays(int days) {
        if (days > 0) {
            this.deliveryDays = days;
        } else {
            System.out.println("Delivery days must be greater than 0.");
        }
    }

    @Override
    public void displayInfo() {
        System.out.println(getId() + " | " + getTitle() + " | " + category + " | "
                + price + " TK | " + deliveryDays + " days | by " + freelancerName);
    }
}
