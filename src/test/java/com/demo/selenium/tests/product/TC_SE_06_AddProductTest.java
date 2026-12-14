package com.demo.selenium.tests.product;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_06 - Them san pham hop le (BR-PROD-02). Loai: Positive.
 */
@DisplayName("TC_SE_06 - Them san pham hop le")
class TC_SE_06_AddProductTest extends SeleniumBase {

    @Test
    @DisplayName("Them SP005 -> thong bao thanh cong, bang co 5 dong")
    void themSanPhamHopLe() {
        ProductPage page = loginAs("admin", "Admin@123");

        page.fillForm("SP005", "Cap sac Anker 65W", "650000", "20", "Phu kien").clickSave();
        shot("sau-khi-them");

        assertEquals("Them san pham thanh cong!", page.getSuccessMessage(),
                "Loi hien thi (neu co): " + page.getErrorMessage());
        assertTrue(page.hasRow("SP005"), "Phai co dong SP005");
        assertEquals("Cap sac Anker 65W", page.getRowName("SP005"));
        assertEquals(5, page.getRowCount());
    }
}
