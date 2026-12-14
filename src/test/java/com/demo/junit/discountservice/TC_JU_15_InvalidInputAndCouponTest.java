package com.demo.junit.discountservice;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_15 - [NEG] Dau vao khong hop le va ma giam gia khong hop le (BR-DISC-01, BR-DISC-03).
 * Loai: Negative.
 */
@DisplayName("TC_JU_15 - DiscountService.calculateFinalPrice that bai: dau vao / coupon khong hop le")
class TC_JU_15_InvalidInputAndCouponTest {

    private static final String MSG_PRICE = "Don gia phai lon hon 0";
    private static final String MSG_QUANTITY = "So luong mua phai lon hon 0";
    private static final String MSG_COUPON = "Ma giam gia khong hop le";

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    static Stream<Arguments> invalidCases() {
        return Stream.of(
                Arguments.of("(a) don gia 0", 0.0, 1, "", MSG_PRICE),
                Arguments.of("(b) don gia am", -1000.0, 1, "", MSG_PRICE),
                Arguments.of("(c) so luong 0", 100_000.0, 0, "", MSG_QUANTITY),
                Arguments.of("(d) so luong am", 100_000.0, -1, "", MSG_QUANTITY),
                Arguments.of("(e) coupon 'ABC123' khong hop le", 600_000.0, 1, "ABC123", MSG_COUPON),
                Arguments.of("(f) coupon 'FREESHIP' khong hop le", 600_000.0, 1, "FREESHIP", MSG_COUPON)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCases")
    @DisplayName("Dau vao / coupon sai phai nem IllegalArgumentException dung thong bao")
    void calculateThatBai(String label, double unitPrice, int quantity, String coupon, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new DiscountService().calculateFinalPrice(unitPrice, quantity, coupon));

        assertTrue(ex.getMessage().startsWith(expectedMessage),
                "Thong bao thuc te: " + ex.getMessage());
    }
}
