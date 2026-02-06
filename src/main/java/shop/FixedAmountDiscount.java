package shop;

import java.math.BigDecimal;
import java.util.Objects;

public final class FixedAmountDiscount implements Discount {
    private final BigDecimal amount;

    public FixedAmountDiscount(BigDecimal amount) {
        this.amount = Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) throw new IllegalArgumentException("amount måste vara >= 0");
    }

    @Override
    public BigDecimal apply(BigDecimal currentTotal) {
        Objects.requireNonNull(currentTotal, "currentTotal");
        return currentTotal.subtract(amount);
    }
}
