/** An order with a strict status flow: IN_PROGRESS -> SUBMITTED -> COMPLETED */
public class Order {
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String SUBMITTED = "SUBMITTED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";

    private String orderId;
    private String clientEmail;
    private String freelancerEmail;
    private String gigId;
    private String title;
    private String requirement;
    private double amount;
    private String status;
    private boolean reviewed;

    public Order(String orderId, String clientEmail, String freelancerEmail, String gigId, String title,
                 String requirement, double amount, String status, boolean reviewed) {
        this.orderId = orderId;
        this.clientEmail = clientEmail;
        this.freelancerEmail = freelancerEmail;
        this.gigId = gigId;
        this.title = title;
        this.requirement = requirement;
        this.amount = amount;
        this.status = status;
        this.reviewed = reviewed;
    }

    public String getOrderId() { return orderId; }
    public String getClientEmail() { return clientEmail; }
    public String getFreelancerEmail() { return freelancerEmail; }
    public String getGigId() { return gigId; }
    public String getTitle() { return title; }
    public String getRequirement() { return requirement; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public boolean isReviewed() { return reviewed; }
    public void setReviewed(boolean reviewed) { this.reviewed = reviewed; }

    /** Freelancer delivers work (only from IN_PROGRESS) */
    public void submitWork() throws OrderStateTransitionException {
        if (!IN_PROGRESS.equals(status))
            throw new OrderStateTransitionException("Only an IN_PROGRESS order can be submitted.");
        status = SUBMITTED;
    }

    /** Client approves work (only from SUBMITTED) */
    public void approve() throws OrderStateTransitionException {
        if (!SUBMITTED.equals(status))
            throw new OrderStateTransitionException("Funds cannot be released before the work is submitted.");
        status = COMPLETED;
    }

    /** Client cancels (only while IN_PROGRESS) */
    public void cancel() throws OrderStateTransitionException {
        if (!IN_PROGRESS.equals(status))
            throw new OrderStateTransitionException("Only an IN_PROGRESS order can be cancelled.");
        status = CANCELLED;
    }

    /** One line of orders.txt */
    public String toRecord() {
        return String.join("|", orderId, clientEmail, freelancerEmail, gigId, title, requirement,
                "" + amount, status, "" + reviewed);
    }
}