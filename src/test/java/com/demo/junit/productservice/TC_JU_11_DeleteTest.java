package com.demo.junit.productservice;

import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_11 - [EP] Xoa san pham ton tai / khong ton tai (BR-PROD-03). Loai: Positive + Negative.
 */
@DisplayName("TC_JU_11 - ProductService.delete")
class TC_JU_11_DeleteTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @ParameterizedTest(name = "[{index}] delete(id={0}) -> {1}, con {2} san pham")
    @CsvSource({
            "1,   true,  3",
            "999, false, 4"
    })
    @DisplayName("Xoa tra ve true neu xoa duoc, false neu ID khong ton tai")
    void delete(int id, boolean expectedResult, int expectedRemaining) {
        boolean result = productService.delete(id);

        assertEquals(expectedResult, result);
        assertEquals(expectedRemaining, productService.findAll().size());
        if (expectedResult) {
            assertTrue(productService.findById(id).isEmpty(), "San pham da xoa khong con tim thay");
        }
    }
}
