package app;
import java.math.BigDecimal;

public final class AreaChecker {
    private AreaChecker() {}
    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        return inTriangle(x,y,r) || inQuarterCircle(x,y,r) || inSquare(x,y,r);
    }
    private static boolean inTriangle(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.signum() <= 0 && y.signum() >= 0
                && y.compareTo(x.add(x).add(r)) <= 0;
    }
    private static boolean inQuarterCircle(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.signum() <= 0 && y.signum() <= 0
                && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;
    }
    private static boolean inSquare(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.signum() >= 0 && x.compareTo(r) <= 0
                && y.signum() <= 0 && y.compareTo(r.negate()) >= 0;
    }
}
