package com.demo.selenium.tests.product;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * TC_SE_10 - Xoa san pham (BR-PROD-03). Loai: Positive.
 */
@DisplayName("TC_SE_10 - Xoa san pham")
class TC_SE_10_DeleteProductTest extends SeleniumBase {

    @Test
    @DisplayName("Xoa SP004 -> thong bao thanh cong, bang con 3 dong")
    void xoaSanPham() {
        ProductPage page = loginAs("admin", "Admin@123");

        page.clickDelete(4);
        shot("sau-khi-xoa");

        assertEquals("Xoa san pham thanh cong!", page.getSuccessMessage(),
                "Loi hien thi (neu co): " + page.getErrorMessage());
        assertFalse(page.hasRow("SP004"), "Dong SP004 phai bien mat");
        assertEquals(3, page.getRowCount());
    }
}
