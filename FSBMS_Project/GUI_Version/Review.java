/** A 1-5 star review written by a client after order completion */
public class Review {
    private String orderId;
    private String clientEmail;
    private String freelancerEmail;
    private int rating;
    private String comment;

    public Review(String orderId, String clientEmail, String freelancerEmail, int rating, String comment) {
        this.orderId = orderId;
        this.clientEmail = clientEmail;
        this.freelancerEmail = freelancerEmail;
        this.rating = rating;
        this.comment = comment;
    }

    public String getOrderId() { return orderId; }
    public String getClientEmail() { return clientEmail; }
    public String getFreelancerEmail() { return freelancerEmail; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }

    /** One line of reviews.txt */
    public String toRecord() {
        return String.join("|", orderId, clientEmail, freelancerEmail, "" + rating, comment);
    }
}