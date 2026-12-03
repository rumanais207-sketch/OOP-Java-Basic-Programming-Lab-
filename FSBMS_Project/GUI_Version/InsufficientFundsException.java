/** Custom exception thrown when the wallet cannot cover a payment */
public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) { super(message); }
}