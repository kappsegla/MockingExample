package shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public final class ShoppingCart {

    private final Map<String, CartLine> lines = new HashMap<>();
    private final List<Discount> discounts = new ArrayList<>();

    public void addItem(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("product");
        if (quantity <= 0) throw new IllegalArgumentException("quantity måste vara > 0");

        lines.merge(
                product.id(),
                new CartLine(product, quantity),
                (existing, added) -> new CartLine(existing.product(), existing.quantity() + added.quantity())
        );
    }

    public boolean removeItem(String productId) {
        if (productId == null) throw new IllegalArgumentException("productId");
        return lines.remove(productId) != null;
    }

    public void updateQuantity(String productId, int newQuantity) {
        if (productId == null) throw new IllegalArgumentException("productId");
        if (newQuantity < 0) throw new IllegalArgumentException("newQuantity måste vara >= 0");

        CartLine existing = lines.get(productId);
        if (existing == null) {
            throw new IllegalArgumentException("Produkt finns inte i kundvagnen: " + productId);
        }

        if (newQuantity == 0) {
            lines.remove(productId);
            return;
        }

        lines.put(productId, new CartLine(existing.product(), newQuantity));
    }

    public int getQuantity(String productId) {
        CartLine line = lines.get(productId);
        return line == null ? 0 : line.quantity();
    }

    public BigDecimal totalBeforeDiscount() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartLine line : lines.values()) {
            total = total.add(line.product().unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        return money(total);
    }

    public void applyDiscount(Discount discount) {
        if (discount == null) throw new IllegalArgumentException("discount");
        discounts.add(discount);
    }

    public BigDecimal total() {
        BigDecimal total = totalBeforeDiscount();
        for (Discount discount : discounts) {
            total = discount.apply(total);
        }
        if (total.signum() < 0) total = BigDecimal.ZERO;
        return money(total);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private record CartLine(Product product, int quantity) {
        private CartLine {
            Objects.requireNonNull(product, "product");
            if (quantity <= 0) throw new IllegalArgumentException("quantity måste vara > 0");
        }
    }
}
