public interface OrderOperations {
    void placeOrder(String gigId) throws GigNotFoundException;
    void updateStatus(String orderId, String newStatus) throws OrderStateTransitionException;
}
