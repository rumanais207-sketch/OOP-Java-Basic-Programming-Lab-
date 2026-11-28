public class SwapVariables {
    public static void main(String[] args) {
        int x = 10, y = 20;
        System.out.println("Before: x = " + x + ", y = " + y);
        int temp = x;
        x = y;
        y = temp;
        System.out.println("After:  x = " + x + ", y = " + y);
    }
}