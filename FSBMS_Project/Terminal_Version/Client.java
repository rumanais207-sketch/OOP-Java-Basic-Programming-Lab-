public class Client extends User {
    private double walletBalance;
    private double totalSpent;
    private double activeEscrow;

    public Client(String userId, String name, String email, String password) {
        super(userId, name, email, password, "Client");
        this.walletBalance = 0;
        this.totalSpent = 0;
        this.activeEscrow = 0;
    }

    public double getWalletBalance() { return walletBalance; }
    public double getTotalSpent() { return totalSpent; }
    public double getActiveEscrow() { return activeEscrow; }

    public void setWalletBalance(double b) {
        if (b >= 0) walletBalance = b;
    }

    public void setFinancials(double spent, double escrow) {
        this.totalSpent = spent;
        this.activeEscrow = escrow;
    }

    public void addEscrow(double amount) {
        activeEscrow += amount;
        totalSpent += amount;
    }

    public void releaseEscrow(double amount) {
        activeEscrow -= amount;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            walletBalance += amount;
        } else {
            System.out.println("Invalid amount.");
        }
    }

    public void payForOrder(double amount) throws InsufficientFundsException {
        if (amount > walletBalance) {
            throw new InsufficientFundsException("Insufficient funds! Balance: " + walletBalance + " TK, Required: " + amount + " TK");
        }
        walletBalance -= amount;
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== Client Dashboard ===");
        System.out.println("Name: " + getName());
        System.out.println("Wallet Balance: " + walletBalance + " TK");
        System.out.println("Total Spent: " + totalSpent + " TK");
        System.out.println("Active Escrow: " + activeEscrow + " TK");
    }
}