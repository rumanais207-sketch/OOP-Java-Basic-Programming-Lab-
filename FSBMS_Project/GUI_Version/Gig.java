/** A service listing created by a freelancer */
public class Gig {
    private String gigId;
    private String freelancerEmail;
    private String title;
    private String category;
    private double price;
    private int deliveryDays;

    public Gig(String gigId, String freelancerEmail, String title, String category, double price, int deliveryDays) {
        this.gigId = gigId;
        this.freelancerEmail = freelancerEmail;
        this.title = title;
        this.category = category;
        this.price = price;
        this.deliveryDays = deliveryDays;
    }

    public String getGigId() { return gigId; }
    public String getFreelancerEmail() { return freelancerEmail; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getDeliveryDays() { return deliveryDays; }

    /** Validated price update (used by Edit Gig) */
    public void setPrice(double price) {
        if (price <= 0) throw new IllegalArgumentException("Price must be positive.");
        this.price = price;
    }

    /** One line of gigs.txt */
    public String toRecord() {
        return String.join("|", gigId, freelancerEmail, title, category, "" + price, "" + deliveryDays);
    }
}