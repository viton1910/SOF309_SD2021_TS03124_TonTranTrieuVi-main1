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
 * TC_JU_13 - [BVA] Coupon SALE10 / VIP50K: nguong 500.000d va tran giam 100.000d
 * (khong giam theo so luong) (BR-DISC-03). Loai: Positive.
 */
@DisplayName("TC_JU_13 - DiscountService.calculateFinalPrice: coupon, nguong 500.000 va tran 100.000")
class TC_JU_13_CouponThresholdAndCapTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) 499999 x 1 SALE10 -> khong giam them", 499_999.0, 1, "SALE10", 499_999.0),
                Arguments.of("(b) 500000 x 1 SALE10 -> giam 10%", 500_000.0, 1, "SALE10", 450_000.0),
                Arguments.of("(c) 499999 x 1 VIP50K -> khong giam them", 499_999.0, 1, "VIP50K", 499_999.0),
                Arguments.of("(d) 500000 x 1 VIP50K -> giam 50.000", 500_000.0, 1, "VIP50K", 450_000.0),
                Arguments.of("(e) 600000 x 1 VIP50K -> giam 50.000", 600_000.0, 1, "VIP50K", 550_000.0),
                Arguments.of("(f) 200000 x 3 SALE10 -> giam 60.000", 200_000.0, 3, "SALE10", 540_000.0),
                Arguments.of("(g) 1000000 x 1 SALE10 -> dung muc tran 100.000", 1_000_000.0, 1, "SALE10", 900_000.0),
                Arguments.of("(h) 1100000 x 1 SALE10 -> vuot tran, giam toi da 100.000", 1_100_000.0, 1, "SALE10", 1_000_000.0),
                Arguments.of("(i) 2000000 x 1 SALE10 -> giam toi da 100.000", 2_000_000.0, 1, "SALE10", 1_900_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Coupon ap dung dung nguong va tran giam")
    void calculate(String label, double unitPrice, int quantity, String coupon, double expected) {
        double actual = assertDoesNotThrow(() -> discountService.calculateFinalPrice(unitPrice, quantity, coupon));

        assertEquals(expected, actual, 0.01);
    }
}
