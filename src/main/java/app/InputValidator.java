package app;

import java.math.BigDecimal;
import java.util.Set;

public final class InputValidator {
    private static final Set<String> RADII = Set.of("1", "1.5", "2", "2.5", "3");
    private InputValidator() {
    }

    public static BigDecimal decimal(String raw) {
        if (raw == null || raw.length() > 256) {
            throw new IllegalArgumentException("Некорректное число");
        }
        String s = raw.trim().replace(',', '.');
        if (!s.matches("-?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("Некорректное число");
        }
        return new BigDecimal(s);
    }

    private static boolean range(BigDecimal v, int lo, int hi) {
        return v.compareTo(BigDecimal.valueOf(lo)) >= 0 && v.compareTo(BigDecimal.valueOf(hi)) <= 0;
    }

    public static void validate(BigDecimal x, BigDecimal y, BigDecimal r, boolean graph) {
        if (graph ? !range(x, -5, 5) : !range(x, -5, 3) || x.stripTrailingZeros().scale()>0)
        throw new IllegalArgumentException("Недопустимое значение X");
        if (!range(y, graph ? -5 : -3, graph ? 5 : 3)) {
            throw new IllegalArgumentException("Недопустимое значение Y");
        }
        if (!RADII.contains(r.stripTrailingZeros().toPlainString())) {
            throw new IllegalArgumentException("Недопустимое значение R");
        }
    }
}
