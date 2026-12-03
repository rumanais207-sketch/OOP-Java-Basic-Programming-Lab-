/** Freelancer (seller) with earnings, pending escrow and rating */
public class Freelancer extends User {
    private String skillList;
    private double totalEarnings;
    private double pendingEscrow;
    private int ratingSum;
    private int ratingCount;

    public Freelancer(String userId, String name, String email, String password, String skillList) {
        super(userId, name, email, password, "Freelancer");
        this.skillList = skillList;
    }

    public String getSkillList() { return skillList; }
    public double getTotalEarnings() { return totalEarnings; }
    public double getPendingEscrow() { return pendingEscrow; }
    public int getRatingCount() { return ratingCount; }

    /** Average star rating (0 if nobody has reviewed yet) */
    public double getRatingScore() { return ratingCount == 0 ? 0 : (double) ratingSum / ratingCount; }

    /** Restores saved statistics from file */
    public void setStats(double earned, double pending, int sum, int count) {
        this.totalEarnings = earned;
        this.pendingEscrow = pending;
        this.ratingSum = sum;
        this.ratingCount = count;
    }

    public int getRatingSum() { return ratingSum; }

    /** New order: money waits in pending funds */
    public void addPending(double amount) { pendingEscrow += amount; }

    /** Approved order: pending funds become earnings */
    public void releasePending(double amount) { pendingEscrow -= amount; totalEarnings += amount; }

    /** Cancelled order: pending funds are removed */
    public void removePending(double amount) { pendingEscrow -= amount; }

    /** Adds one review rating and updates the average automatically */
    public void addRating(int stars) { ratingSum += stars; ratingCount++; }

    /** Badge based on rating and number of reviews */
    public String getBadgeLevel() {
        if (ratingCount >= 3 && getRatingScore() >= 4.5) return "Top Rated";
        if (ratingCount >= 1 && getRatingScore() >= 4.0) return "Rising Talent";
        return "New Seller";
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== Freelancer Dashboard ===");
        System.out.println("Earned: " + totalEarnings + " TK | Pending: " + pendingEscrow + " TK | Rating: " + getRatingScore());
    }
}