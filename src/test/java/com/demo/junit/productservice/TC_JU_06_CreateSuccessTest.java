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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_06 - [EP+BVA] Them san pham hop le, gom cac gia tri bien hop le va chuan hoa ma viet hoa
 * (BR-PROD-02). Loai: Positive.
 */
@DisplayName("TC_JU_06 - ProductService.create thanh cong")
class TC_JU_06_CreateSuccessTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    static Stream<Arguments> validProducts() {
        return Stream.of(
                Arguments.of("(a) ma viet thuong 'sp005' duoc chuan hoa",
                        "sp005", "Cap sac Anker 65W", 650000.0, 20, "Phu kien", "SP005"),
                Arguments.of("(b) bien duoi: ten 3 ky tu, gia 1, SL 0",
                        "SP006", "abc", 1.0, 0, "Phu kien", "SP006"),
                Arguments.of("(c) bien tren: ten 100 ky tu, gia 1 ty, SL 10000",
                        "SP007", "n".repeat(100), 1_000_000_000.0, 10_000, "Phu kien", "SP007")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validProducts")
    @DisplayName("Them hop le tao san pham moi voi id=5 va du lieu dung")
    void createThanhCong(String label, String code, String name, double price, int quantity,
                         String category, String expectedCode) {
        Product created = assertDoesNotThrow(() -> productService.create(code, name, price, quantity, category));

        assertEquals(5, created.getId());
        assertEquals(expectedCode, created.getCode());
        assertEquals(5, productService.findAll().size());

        Product stored = productService.findById(5).orElseThrow();
        assertEquals(expectedCode, stored.getCode());
        assertEquals(name, stored.getName());
        assertEquals(price, stored.getPrice(), 0.001);
        assertEquals(quantity, stored.getQuantity());
        assertEquals(category, stored.getCategory());
        assertTrue(productService.findAll().stream().anyMatch(p -> p.getCode().equals(expectedCode)));
    }
}
