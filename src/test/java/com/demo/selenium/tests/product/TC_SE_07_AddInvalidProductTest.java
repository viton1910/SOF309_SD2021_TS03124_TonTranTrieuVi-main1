package com.demo.selenium.tests.product;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * TC_SE_07 - Them san pham khong hop le (BR-PROD-02). Loai: Negative.
 * Bo gia tri mac dinh hop le: SP005, Cap sac Anker 65W, 650000, 20, Phu kien; moi dong chi doi truong duoc neu.
 */
@DisplayName("TC_SE_07 - Them san pham khong hop le")
class TC_SE_07_AddInvalidProductTest extends SeleniumBase {

    static Stream<Arguments> invalidProducts() {
        return Stream.of(
                Arguments.of("(a) gia 0", "SP005", "Cap sac Anker 65W", "0", "20",
                        "Gia san pham phai lon hon 0 va <= 1 ty"),
                Arguments.of("(b) ma SP001 trung", "SP001", "Cap sac Anker 65W", "650000", "20",
                        "Ma san pham da ton tai: SP001"),
                Arguments.of("(c) ten 2 ky tu", "SP005", "ab", "650000", "20",
                        "Ten san pham phai tu 3-100 ky tu"),
                Arguments.of("(d) so luong -1", "SP005", "Cap sac Anker 65W", "650000", "-1",
                        "So luong phai tu 0 den 10000")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidProducts")
    @DisplayName("Du lieu sai: hien loi, bang van 4 dong, khong co SP005")
    void themKhongHopLe(String label, String code, String name, String price, String quantity,
                        String expectedError) {
        ProductPage page = loginAs("admin", "Admin@123");

        page.fillForm(code, name, price, quantity, "Phu kien").clickSave();
        shot("ket-qua");

        assertEquals(expectedError, page.getErrorMessage());
        assertEquals(4, page.getRowCount());
        assertFalse(page.hasRow("SP005"), "Khong duoc co SP005");
    }
}
