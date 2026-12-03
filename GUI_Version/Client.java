/** Client (buyer) with wallet and escrow handling */
public class Client extends User {
    private double walletBalance;
    private double totalSpent;
    private double activeEscrow;

    public Client(String userId, String name, String email, String password) {
        super(userId, name, email, password, "Client");
    }

    public double getWalletBalance() { return walletBalance; }
    public double getTotalSpent() { return totalSpent; }
    public double getActiveEscrow() { return activeEscrow; }

    /** Restores saved financial values from file */
    public void setFinancials(double wallet, double spent, double escrow) {
        this.walletBalance = wallet;
        this.totalSpent = spent;
        this.activeEscrow = escrow;
    }

    /** Adds money to the wallet (rejects zero/negative amounts) */
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        walletBalance += amount;
    }

    /** Moves money from wallet into escrow when an order is placed */
    public void holdEscrow(double amount) throws InsufficientFundsException {
        if (amount > walletBalance)
            throw new InsufficientFundsException("Insufficient wallet balance. Please deposit money first.");
        walletBalance -= amount;
        activeEscrow += amount;
    }

    /** Releases escrow to the freelancer after approval (counts as spent) */
    public void releaseEscrow(double amount) {
        activeEscrow -= amount;
        totalSpent += amount;
    }

    /** Returns escrow back to the wallet when an order is cancelled */
    public void refundEscrow(double amount) {
        activeEscrow -= amount;
        walletBalance += amount;
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== Client Dashboard ===");
        System.out.println("Wallet: " + walletBalance + " TK | Total Spent: " + totalSpent + " TK | Active Escrow: " + activeEscrow + " TK");
    }
}