package app;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class CheckResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private final BigDecimal x, y, r;
    private final boolean hit;
    private final String serverTime;
    private final long executionTimeNs;
    public CheckResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, long executionTimeNs) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.executionTimeNs = executionTimeNs;
        this.serverTime = Instant.now().toString();
    }

    public String getX() {
        return x.toPlainString();
    }

    public String getY() {
        return y.toPlainString();
    }

    public String getR() {
        return r.stripTrailingZeros().toPlainString();
    }

    public boolean isHit() {
        return hit;
    }

    public String getServerTime() {
        return serverTime;
    }

    public String getExecutionTime() {
        return BigDecimal.valueOf(executionTimeNs, 6).toPlainString();
    }
}
