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
 * TC_JU_12 - [BVA] Gia cuoi khi khong dung coupon: bac giam theo so luong 0% / 5% / 10%
 * (BR-DISC-02, BR-DISC-03). Loai: Positive.
 */
@DisplayName("TC_JU_12 - DiscountService.calculateFinalPrice: khong coupon, bac giam theo so luong")
class TC_JU_12_NoCouponBulkTierTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) 100000 x 4, coupon rong -> khong giam", 100_000.0, 4, "", 400_000.0),
                Arguments.of("(b) 10000 x 1 -> khong giam", 10_000.0, 1, "", 10_000.0),
                Arguments.of("(c) 10000 x 4, coupon null", 10_000.0, 4, null, 40_000.0),
                Arguments.of("(d) 10000 x 4, coupon khoang trang", 10_000.0, 4, "   ", 40_000.0),
                Arguments.of("(e) 10000 x 5 -> giam 5%", 10_000.0, 5, "", 47_500.0),
                Arguments.of("(f) 10000 x 9 -> giam 5%", 10_000.0, 9, "", 85_500.0),
                Arguments.of("(g) 10000 x 10 -> giam 10%", 10_000.0, 10, "", 90_000.0),
                Arguments.of("(h) 10000 x 11 -> giam 10%", 10_000.0, 11, "", 99_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Gia cuoi dung theo bac giam gia so luong")
    void calculate(String label, double unitPrice, int quantity, String coupon, double expected) {
        double actual = assertDoesNotThrow(() -> discountService.calculateFinalPrice(unitPrice, quantity, coupon));

        assertEquals(expected, actual, 0.01);
    }
}
