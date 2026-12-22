package app;

import java.math.BigDecimal;

public class AreaCheckerTest {
    private static BigDecimal d(String x){
        return new BigDecimal(x);
    }

    private static void test(String x, String y, String r, boolean expected){
        if (AreaChecker.isHit(d(x), d(y), d(r))!=expected)throw new AssertionError(x + "," + y + "," + r);
    }

    private static void invalid(String x, String y, String r, boolean graph){
        try{
            InputValidator.validate(d(x), d(y), d(r), graph);
        }catch (IllegalArgumentException e){
            return;
        }throw new AssertionError("Invalid accepted");
    }

    public static void main(String[] args){
        test("0", "0", "2", true);
        test("-1", "0", "2", true);
        test("0", "2", "2", true);
        test("-.5", "1", "2", true);
        test("-.5", "1.00000000000000000001", "2", false);
        test("-1.1", "0.1", "2", false);
        test("-2", "0", "2", true);
        test("0", "-2", "2", true);
        test("-1.2", "-1.6", "2", true);
        test("-1.2", "-1.6000000000000001", "2", false);
        test("2", "-2", "2", true);
        test("2.01", "-2", "2", false);
        test("1", "1", "2", false);
        test("2.5", "-2.5", "2.5", true);
        test("-1.25", "0.01", "2.5", false);
        invalid("1.5", "0", "2", false);
        invalid("4", "0", "2", false);
        invalid("0", "3.00000000000000001", "2", false);
        invalid("0", "0", "2.1", false);
        invalid("5.1", "0", "2", true);
        InputValidator.validate(d("1.5"), d("-4"), d("2.50"), true);
        System.out.println("21 checks passed");
    }
}
