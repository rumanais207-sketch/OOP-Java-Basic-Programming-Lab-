public class CustomOffer {
    private String offerId;
    private String clientId;
    private String freelancerId;
    private String title;
    private String description;
    private double price;
    private String status; // "PENDING", "ACCEPTED", "REJECTED"

    public CustomOffer(String offerId, String clientId, String freelancerId, String title, String description, double price, String status) {
        this.offerId = offerId;
        this.clientId = clientId;
        this.freelancerId = freelancerId;
        this.title = title;
        this.description = description;
        this.price = price;
        this.status = status;
    }

    public String getOfferId() {
        return offerId;
    }

    public String getClientId() {
        return clientId;
    }

    public String getFreelancerId() {
        return freelancerId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayOffer() {
        System.out.println("Offer ID: " + offerId + " | Title: " + title + " | Price: " + price + " TK | Status: " + status);
        System.out.println("Description: " + description);
    }
}