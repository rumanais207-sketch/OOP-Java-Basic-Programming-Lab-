public class FeeCalculator {
    public static double calculateFee(double amount) {
        return amount * 0.05; // 5% platform fee
    }

    public static double calculateFee(double amount, double discount) {
        double fee = amount * 0.05;
        return Math.max(0, fee - discount);
    }
}