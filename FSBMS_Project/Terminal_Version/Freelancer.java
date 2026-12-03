public class Freelancer extends User {
    private String skillsList;
    private double totalEarnings;
    private double pendingEscrow;
    private double ratingsScore;

    public Freelancer(String userId, String name, String email, String password, String skillsList) {
        super(userId, name, email, password, "Freelancer");
        this.skillsList = skillsList;
        this.totalEarnings = 0;
        this.pendingEscrow = 0;
        this.ratingsScore = 0;
    }

    public String getSkillsList() { return skillsList; }
    public double getTotalEarnings() { return totalEarnings; }
    public double getPendingEscrow() { return pendingEscrow; }
    public double getRatingsScore() { return ratingsScore; }

    public void restore(double earned, double pending, double rating) {
        this.totalEarnings = earned;
        this.pendingEscrow = pending;
        this.ratingsScore = rating;
    }

    public void addPending(double amount) {
        pendingEscrow += amount;
    }

    public void releasePending(double amount) {
        pendingEscrow -= amount;
        totalEarnings += amount;
    }

    public void updateRating(double newRating) {
        if (this.ratingsScore == 0) {
            this.ratingsScore = newRating;
        } else {
            this.ratingsScore = (this.ratingsScore + newRating) / 2.0;
        }
    }

    // নতুন ফিচার: ব্যাজ বা লেভেল সিস্টেম
    public String getBadgeLevel() {
        if (ratingsScore >= 4.5 && totalEarnings >= 5000) {
            return "Top Rated Seller 🌟";
        } else if (ratingsScore >= 4.0) {
            return "Level 1 Seller 🚀";
        } else {
            return "Rising Talent 🐣";
        }
    }

    public Gig createGig(String id, String title, String category, double price, int deliveryDays) {
        return new Gig(id, title, category, price, deliveryDays, getUserId(), getName());
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== Freelancer Dashboard ===");
        System.out.println("Name: " + getName());
        System.out.println("Badge Level: " + getBadgeLevel());
        System.out.println("Skills: " + skillsList);
        System.out.println("Total Earned: " + totalEarnings + " TK");
        System.out.println("Pending Funds: " + pendingEscrow + " TK");
        System.out.println("Rating: " + ratingsScore + " Stars");
    }
}