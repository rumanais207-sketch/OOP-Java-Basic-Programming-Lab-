import java.util.Scanner;

public class AverageOfThree {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.print("Enter three numbers: ");
        double a = in.nextDouble();
        double b = in.nextDouble();
        double c = in.nextDouble();
        System.out.println("Average is: " + (a + b + c) / 3);
        in.close();
    }
}