package com.demo.junit.discountservice;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_JU_14 - [BVA] Coupon ket hop giam theo so luong: nguong 500.000d tinh tren so tien
 * SAU giam theo so luong (afterBulk) (BR-DISC-02, BR-DISC-03). Loai: Positive.
 *
 * Luu y: Expected suy ra tu BUSINESS_RULES.md, khong suy ra tu code DEV.
 * Cac dong (a), (b), (f) se FAIL neu code so sanh nguong voi subtotal thay vi afterBulk.
 */
@DisplayName("TC_JU_14 - DiscountService.calculateFinalPrice: coupon tinh tren afterBulk")
class TC_JU_14_CouponAfterBulkTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) 100000 x 5 SALE10: afterBulk 475.000 < 500.000 -> khong giam them",
                        100_000.0, 5, "SALE10", 475_000.0),
                Arguments.of("(b) 100000 x 5 VIP50K: afterBulk 475.000 -> khong giam them",
                        100_000.0, 5, "VIP50K", 475_000.0),
                Arguments.of("(c) 100000 x 6 SALE10: afterBulk 570.000 -> giam 57.000",
                        100_000.0, 6, "SALE10", 513_000.0),
                Arguments.of("(d) 100000 x 6 VIP50K: afterBulk 570.000 -> giam 50.000",
                        100_000.0, 6, "VIP50K", 520_000.0),
                Arguments.of("(e) 100000 x 10 SALE10: afterBulk 900.000 -> giam 90.000",
                        100_000.0, 10, "SALE10", 810_000.0),
                Arguments.of("(f) 105263 x 5 SALE10: afterBulk 499.999,25 -> khong giam them",
                        105_263.0, 5, "SALE10", 499_999.25),
                Arguments.of("(g) 105264 x 5 SALE10: afterBulk 500.004 -> giam 50.000,4",
                        105_264.0, 5, "SALE10", 450_003.6)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Nguong coupon phai tinh tren afterBulk")
    void calculate(String label, double unitPrice, int quantity, String coupon, double expected) {
        double actual = assertDoesNotThrow(() -> discountService.calculateFinalPrice(unitPrice, quantity, coupon));

        assertEquals(expected, actual, 0.01);
    }
}
