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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_JU_09 - [EP] Cap nhat san pham hop le: giu nguyen ma cua chinh minh hoac doi sang ma chua dung
 * (BR-PROD-02). Loai: Positive.
 */
@DisplayName("TC_JU_09 - ProductService.update thanh cong")
class TC_JU_09_UpdateSuccessTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    static Stream<Arguments> validUpdates() {
        return Stream.of(
                Arguments.of("(a) giu nguyen ma SP001 cua chinh no",
                        1, "SP001", "Ban phim co Keychron K2 V2", 1_950_000.0, 12, "Phu kien", "SP001"),
                Arguments.of("(b) doi sang ma chua dung 'sp009' -> chuan hoa SP009",
                        2, "sp009", "Chuot Logitech MX Anywhere", 1_500_000.0, 5, "Phu kien", "SP009")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validUpdates")
    @DisplayName("Cap nhat hop le khong bao trung ma voi chinh no va phan anh gia tri moi")
    void updateThanhCong(String label, int id, String code, String name, double price,
                         int quantity, String category, String expectedCode) {
        assertDoesNotThrow(() -> productService.update(id, code, name, price, quantity, category));

        Product updated = productService.findById(id).orElseThrow();
        assertEquals(expectedCode, updated.getCode());
        assertEquals(name, updated.getName());
        assertEquals(price, updated.getPrice(), 0.001);
        assertEquals(quantity, updated.getQuantity());
        assertEquals(category, updated.getCategory());
        assertEquals(4, productService.findAll().size());
    }
}
