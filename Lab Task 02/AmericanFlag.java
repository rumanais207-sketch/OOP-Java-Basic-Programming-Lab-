public class AmericanFlag {
    public static void main(String[] args) {
        String stripes = "=".repeat(34);
        for (int i = 0; i < 9; i++) {
            if (i % 2 == 0) {
                System.out.println("* * * * * * " + stripes);
            } else {
                System.out.println(" * * * * *  " + stripes);
            }
        }
        for (int i = 0; i < 6; i++) {
            System.out.println("=".repeat(46));
        }
    }
}