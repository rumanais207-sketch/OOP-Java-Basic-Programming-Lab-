/** Custom exception thrown for illegal order status changes */
public class OrderStateTransitionException extends Exception {
    public OrderStateTransitionException(String message) { super(message); }
}
