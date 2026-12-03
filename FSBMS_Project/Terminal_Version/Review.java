public class Review {
    private String orderId;
    private String clientId;
    private String freelancerId;
    private int rating;
    private String comment;

    public Review(String orderId, String clientId, String freelancerId, int rating, String comment) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.freelancerId = freelancerId;
        this.rating = rating;
        this.comment = comment;
    }

    public String getOrderId() { return orderId; }
    public String getClientId() { return clientId; }
    public String getFreelancerId() { return freelancerId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }

    public void displayInfo() {
        System.out.println("Order ID: " + orderId + " | Rating: " + rating + " Star(s) | Comment: " + comment);
    }
}