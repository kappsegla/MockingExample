package shop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ShoppingCart – TDD")
class ShoppingCartTest {

    @Test
    @DisplayName("Givet tom kundvagn – när addItem – så finns varan med rätt quantity")
    void addItem_addsNewLine() {
        ShoppingCart cart = new ShoppingCart();
        Product apple = new Product("A1", "Apple", new BigDecimal("10.00"));

        cart.addItem(apple, 2);

        assertThat(cart.getQuantity("A1")).isEqualTo(2);
        assertThat(cart.totalBeforeDiscount()).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("Givet befintlig vara – när addItem igen – så summeras quantity")
    void addItem_sumsQuantities() {
        ShoppingCart cart = new ShoppingCart();
        Product apple = new Product("A1", "Apple", new BigDecimal("10.00"));

        cart.addItem(apple, 2);
        cart.addItem(apple, 3);

        assertThat(cart.getQuantity("A1")).isEqualTo(5);
        assertThat(cart.totalBeforeDiscount()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("Givet flera varor – när totalBeforeDiscount – så summeras raderna")
    void totalBeforeDiscount_sumsLines() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("10.00")), 2);
        cart.addItem(new Product("B1", "Banana", new BigDecimal("7.50")), 4);

        assertThat(cart.totalBeforeDiscount()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("Givet att en vara finns – när removeItem – så tas den bort")
    void removeItem_removesExisting() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("10.00")), 2);

        boolean removed = cart.removeItem("A1");

        assertThat(removed).isTrue();
        assertThat(cart.getQuantity("A1")).isZero();
        assertThat(cart.totalBeforeDiscount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Givet att varan inte finns – när removeItem – så returneras false")
    void removeItem_returnsFalseWhenMissing() {
        ShoppingCart cart = new ShoppingCart();

        boolean removed = cart.removeItem("NOPE");

        assertThat(removed).isFalse();
    }

    @Test
    @DisplayName("Givet befintlig vara – när updateQuantity – så uppdateras quantity")
    void updateQuantity_updatesExisting() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("10.00")), 2);

        cart.updateQuantity("A1", 7);

        assertThat(cart.getQuantity("A1")).isEqualTo(7);
        assertThat(cart.totalBeforeDiscount()).isEqualByComparingTo("70.00");
    }

    @Test
    @DisplayName("Givet befintlig vara – när updateQuantity till 0 – så tas varan bort")
    void updateQuantity_zeroRemovesLine() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("10.00")), 2);

        cart.updateQuantity("A1", 0);

        assertThat(cart.getQuantity("A1")).isZero();
        assertThat(cart.totalBeforeDiscount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Givet att varan saknas – när updateQuantity – så kastas IllegalArgumentException")
    void updateQuantity_missingProduct_throws() {
        ShoppingCart cart = new ShoppingCart();

        assertThatThrownBy(() -> cart.updateQuantity("A1", 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("finns inte");
    }

    @Test
    @DisplayName("Givet varor i kundvagn – när procent-rabatt appliceras – så minskar totalen")
    void total_appliesPercentageDiscount() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("100.00")), 1);

        cart.applyDiscount(new PercentageDiscount(new BigDecimal("10"))); // 10%

        assertThat(cart.total()).isEqualByComparingTo("90.00");
    }

    @Test
    @DisplayName("Givet varor i kundvagn – när fast rabatt appliceras – så minskar totalen")
    void total_appliesFixedDiscount() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("100.00")), 1);

        cart.applyDiscount(new FixedAmountDiscount(new BigDecimal("15.50")));

        assertThat(cart.total()).isEqualByComparingTo("84.50");
    }

    @Test
    @DisplayName("Givet liten total – när rabatt är större än total – så blir totalen aldrig negativ")
    void total_neverNegative() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("10.00")), 1);

        cart.applyDiscount(new FixedAmountDiscount(new BigDecimal("999.00")));

        assertThat(cart.total()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Kanttest: addItem med quantity <= 0 kastar IllegalArgumentException")
    void addItem_invalidQuantity_throws() {
        ShoppingCart cart = new ShoppingCart();
        Product apple = new Product("A1", "Apple", new BigDecimal("10.00"));

        assertThatThrownBy(() -> cart.addItem(apple, 0))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> cart.addItem(apple, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Kanttest: addItem med null product kastar IllegalArgumentException")
    void addItem_nullProduct_throws() {
        ShoppingCart cart = new ShoppingCart();

        assertThatThrownBy(() -> cart.addItem(null, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("product");
    }

    @Test
    @DisplayName("Kanttest: updateQuantity med negativt värde kastar IllegalArgumentException")
    void updateQuantity_negative_throws() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Product("A1", "Apple", new BigDecimal("10.00")), 1);

        assertThatThrownBy(() -> cart.updateQuantity("A1", -5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Kanttest: removeItem med null productId kastar IllegalArgumentException")
    void removeItem_nullProductId_throws() {
        ShoppingCart cart = new ShoppingCart();

        assertThatThrownBy(() -> cart.removeItem(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("productId");
    }

    @Test
    @DisplayName("Kanttest: updateQuantity med null productId kastar IllegalArgumentException")
    void updateQuantity_nullProductId_throws() {
        ShoppingCart cart = new ShoppingCart();

        assertThatThrownBy(() -> cart.updateQuantity(null, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("productId");
    }

    @Test
    @DisplayName("Kanttest: applyDiscount med null kastar IllegalArgumentException")
    void applyDiscount_null_throws() {
        ShoppingCart cart = new ShoppingCart();

        assertThatThrownBy(() -> cart.applyDiscount(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("discount");
    }
}
