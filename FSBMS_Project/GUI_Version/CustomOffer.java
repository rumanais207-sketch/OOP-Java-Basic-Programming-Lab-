/** A custom project offer sent by a client to a freelancer */
public class CustomOffer {
    private String offerId;
    private String clientEmail;
    private String freelancerEmail;
    private String title;
    private String description;
    private double price;
    private String status; // PENDING or ACCEPTED

    public CustomOffer(String offerId, String clientEmail, String freelancerEmail, String title,
                       String description, double price, String status) {
        this.offerId = offerId;
        this.clientEmail = clientEmail;
        this.freelancerEmail = freelancerEmail;
        this.title = title;
        this.description = description;
        this.price = price;
        this.status = status;
    }

    public String getOfferId() { return offerId; }
    public String getClientEmail() { return clientEmail; }
    public String getFreelancerEmail() { return freelancerEmail; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** One line of offers.txt */
    public String toRecord() {
        return String.join("|", offerId, clientEmail, freelancerEmail, title, description, "" + price, status);
    }
}