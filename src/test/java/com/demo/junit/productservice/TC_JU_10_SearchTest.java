package com.demo.junit.productservice;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_JU_10 - [EP] Tim kiem theo ma / ten / danh muc khong phan biet hoa/thuong;
 * tu khoa rong tra ve toan bo (BR-PROD-03). Loai: Positive.
 */
@DisplayName("TC_JU_10 - ProductService.search")
class TC_JU_10_SearchTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    static Stream<Arguments> keywords() {
        return Stream.of(
                Arguments.of("(a) 'sp001' theo ma", "sp001", "SP001"),
                Arguments.of("(b) 'CHUOT' theo ten", "CHUOT", "SP002"),
                Arguments.of("(c) 'phu kien' theo danh muc", "phu kien", "SP001,SP002"),
                Arguments.of("(d) 'dell' theo ten", "dell", "SP003"),
                Arguments.of("(e) 'SP00' khop mot phan ma", "SP00", "SP001,SP002,SP003,SP004"),
                Arguments.of("(f) 'xyz' khong khop", "xyz", ""),
                Arguments.of("(g) rong -> toan bo", "", "SP001,SP002,SP003,SP004"),
                Arguments.of("(h) null -> toan bo", null, "SP001,SP002,SP003,SP004"),
                Arguments.of("(i) toan khoang trang -> toan bo", "   ", "SP001,SP002,SP003,SP004")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("keywords")
    @DisplayName("Tim kiem tra ve dung tap san pham, khong nem exception")
    void search(String label, String keyword, String expectedCodes) {
        List<Product> result = assertDoesNotThrow(() -> productService.search(keyword));

        String actualCodes = result.stream().map(Product::getCode).collect(Collectors.joining(","));
        assertEquals(expectedCodes, actualCodes);
    }
}
