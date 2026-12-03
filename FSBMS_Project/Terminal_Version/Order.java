public class Order {
    private String orderId;
    private String clientId;
    private String freelancerId;
    private String gigId;
    private String gigTitle;
    private String requirement;
    private double amount;
    private OrderStatus status;
    private boolean reviewed;

    public Order(String orderId, String clientId, String freelancerId, String gigId,
                 String gigTitle, String requirement, double amount, OrderStatus status, boolean reviewed) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.freelancerId = freelancerId;
        this.gigId = gigId;
        this.gigTitle = gigTitle;
        this.requirement = requirement;
        this.amount = amount;
        this.status = status;
        this.reviewed = reviewed;
    }

    public String getOrderId() { return orderId; }
    public String getClientId() { return clientId; }
    public String getFreelancerId() { return freelancerId; }
    public String getGigId() { return gigId; }
    public String getGigTitle() { return gigTitle; }
    public String getRequirement() { return requirement; }
    public double getAmount() { return amount; }
    public OrderStatus getStatus() { return status; }
    public boolean isReviewed() { return reviewed; }

    public void setReviewed(boolean reviewed) {
        this.reviewed = reviewed;
    }

    public void submitWork() throws OrderStateTransitionException {
        if (status != OrderStatus.IN_PROGRESS) {
            throw new OrderStateTransitionException("Cannot submit: order is " + status);
        }
        status = OrderStatus.SUBMITTED;
    }

    public void approve() throws OrderStateTransitionException {
        if (status != OrderStatus.SUBMITTED) {
            throw new OrderStateTransitionException("Cannot approve: work not submitted.");
        }
        status = OrderStatus.COMPLETED;
    }

    public void cancelOrder() throws OrderStateTransitionException {
        if (status != OrderStatus.IN_PROGRESS) {
            throw new OrderStateTransitionException("Cannot cancel: order is already " + status);
        }
        status = OrderStatus.CANCELLED;
    }

    public void displayInfo() {
        System.out.println(orderId + " | " + gigTitle + " | " + amount + " TK | Status: " + status);
    }
}