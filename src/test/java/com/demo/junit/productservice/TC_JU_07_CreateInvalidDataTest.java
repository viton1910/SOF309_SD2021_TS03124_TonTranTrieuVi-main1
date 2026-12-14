package com.demo.junit.productservice;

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
 * TC_JU_07 - [BVA+NEG] Them san pham that bai do vi pham rang buoc du lieu (BR-PROD-02).
 * Bo gia tri mac dinh hop le: code=SP005, name=Cap sac Anker 65W, price=650000, quantity=20,
 * category=Phu kien; moi dong chi doi truong duoc neu. Loai: Negative.
 */
@DisplayName("TC_JU_07 - ProductService.create that bai: vi pham rang buoc du lieu")
class TC_JU_07_CreateInvalidDataTest {

    private static final String CODE = "SP005";
    private static final String NAME = "Cap sac Anker 65W";
    private static final double PRICE = 650000;
    private static final int QUANTITY = 20;
    private static final String CATEGORY = "Phu kien";

    private static final String MSG_NAME = "Ten san pham phai tu 3-100 ky tu";
    private static final String MSG_PRICE = "Gia san pham phai lon hon 0 va <= 1 ty";
    private static final String MSG_QUANTITY = "So luong phai tu 0 den 10000";
    private static final String MSG_CODE = "Ma san pham khong duoc de trong";
    private static final String MSG_CATEGORY = "Danh muc khong duoc de trong";

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    static Stream<Arguments> invalidProducts() {
        return Stream.of(
                Arguments.of("(a) ten 2 ky tu", CODE, "ab", PRICE, QUANTITY, CATEGORY, MSG_NAME),
                Arguments.of("(b) ten 101 ky tu", CODE, "n".repeat(101), PRICE, QUANTITY, CATEGORY, MSG_NAME),
                Arguments.of("(c) ten null", CODE, null, PRICE, QUANTITY, CATEGORY, MSG_NAME),
                Arguments.of("(d) gia -1", CODE, NAME, -1.0, QUANTITY, CATEGORY, MSG_PRICE),
                Arguments.of("(e) gia 0", CODE, NAME, 0.0, QUANTITY, CATEGORY, MSG_PRICE),
                Arguments.of("(f) gia 1 ty + 1", CODE, NAME, 1_000_000_001.0, QUANTITY, CATEGORY, MSG_PRICE),
                Arguments.of("(g) so luong -1", CODE, NAME, PRICE, -1, CATEGORY, MSG_QUANTITY),
                Arguments.of("(h) so luong 10001", CODE, NAME, PRICE, 10_001, CATEGORY, MSG_QUANTITY),
                Arguments.of("(i) ma rong", "", NAME, PRICE, QUANTITY, CATEGORY, MSG_CODE),
                Arguments.of("(j) ma null", null, NAME, PRICE, QUANTITY, CATEGORY, MSG_CODE),
                Arguments.of("(k) ma toan khoang trang", "   ", NAME, PRICE, QUANTITY, CATEGORY, MSG_CODE),
                Arguments.of("(l) danh muc rong", CODE, NAME, PRICE, QUANTITY, "", MSG_CATEGORY),
                Arguments.of("(m) danh muc null", CODE, NAME, PRICE, QUANTITY, null, MSG_CATEGORY)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidProducts")
    @DisplayName("Du lieu sai phai bi tu choi va khong them san pham")
    void createThatBai(String label, String code, String name, double price, int quantity,
                       String category, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.create(code, name, price, quantity, category));

        assertTrue(ex.getMessage().contains(expectedMessage),
                "Thong bao thuc te: " + ex.getMessage());
        assertEquals(4, productService.findAll().size(), "So san pham phai giu nguyen");
    }
}
