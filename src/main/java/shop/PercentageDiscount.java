package shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class PercentageDiscount implements Discount {
    private final BigDecimal percent;

    public PercentageDiscount(BigDecimal percent) {
        this.percent = Objects.requireNonNull(percent, "percent");
        if (percent.signum() < 0) throw new IllegalArgumentException("percent måste vara >= 0");
    }

    @Override
    public BigDecimal apply(BigDecimal currentTotal) {
        Objects.requireNonNull(currentTotal, "currentTotal");
        BigDecimal factor = BigDecimal.ONE.subtract(percent.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP));
        return currentTotal.multiply(factor);
    }
}
