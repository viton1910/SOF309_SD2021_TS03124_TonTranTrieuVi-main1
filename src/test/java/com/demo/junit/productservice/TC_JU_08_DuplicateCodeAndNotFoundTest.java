package com.demo.junit.productservice;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_08 - [NEG] Trung ma san pham (khong phan biet hoa/thuong) va ID khong ton tai
 * khi them / cap nhat (BR-PROD-02). Loai: Negative.
 */
@DisplayName("TC_JU_08 - ProductService.create/update that bai: trung ma, ID khong ton tai")
class TC_JU_08_DuplicateCodeAndNotFoundTest {

    private static final String NAME = "Cap sac Anker 65W";
    private static final double PRICE = 650000;
    private static final int QUANTITY = 20;
    private static final String CATEGORY = "Phu kien";

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    static Stream<Arguments> invalidOperations() {
        return Stream.of(
                Arguments.of("(a) create voi ma SP001", "create", 0, "SP001", "Ma san pham da ton tai"),
                Arguments.of("(b) create voi ma sp001 (khac hoa/thuong)", "create", 0, "sp001", "Ma san pham da ton tai"),
                Arguments.of("(c) update id=1 sang ma cua SP002", "update", 1, "SP002", "Ma san pham da ton tai: SP002"),
                Arguments.of("(d) update id=999 khong ton tai", "update", 999, "SP999", "Khong tim thay san pham co ID: 999")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidOperations")
    @DisplayName("Trung ma / ID khong ton tai phai bi tu choi va du lieu khong doi")
    void thatBai(String label, String operation, int id, String code, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            if ("create".equals(operation)) {
                productService.create(code, NAME, PRICE, QUANTITY, CATEGORY);
            } else {
                productService.update(id, code, NAME, PRICE, QUANTITY, CATEGORY);
            }
        });

        assertTrue(ex.getMessage().contains(expectedMessage),
                "Thong bao thuc te: " + ex.getMessage());

        // Tac dung phu: du lieu khong bi thay doi
        assertEquals(4, productService.findAll().size());
        Product sp001 = productService.findById(1).orElseThrow();
        assertEquals("SP001", sp001.getCode());
        assertEquals("Ban phim co Keychron K2", sp001.getName());
        assertEquals(1_850_000, sp001.getPrice(), 0.001);
        assertEquals(15, sp001.getQuantity());
        assertEquals("Phu kien", sp001.getCategory());
    }
}
