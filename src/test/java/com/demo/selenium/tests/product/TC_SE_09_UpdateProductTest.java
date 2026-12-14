package com.demo.selenium.tests.product;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_SE_09 - Cap nhat san pham (BR-PROD-02). Loai: Positive.
 *
 * Luu y: Expected suy ra tu BUSINESS_RULES.md (khi cap nhat duoc giu nguyen ma cua chinh minh).
 * Test se FAIL neu form sua khong gui dung id (products.jsp dat ten truong an la "productId"
 * trong khi ProductServlet doc "id").
 */
@DisplayName("TC_SE_09 - Cap nhat san pham")
class TC_SE_09_UpdateProductTest extends SeleniumBase {

    @Test
    @DisplayName("Sua SP001: doi ten va gia -> thong bao cap nhat, khong sinh dong trung ma")
    void capNhatSanPham() {
        ProductPage page = loginAs("admin", "Admin@123");

        page.clickEdit(1);
        shot("buoc2-form-sua");
        page.setName("Ban phim co Keychron K2 V2").setPrice("1950000").clickSave();
        shot("buoc4-sau-khi-luu");

        assertEquals("Cap nhat san pham thanh cong!", page.getSuccessMessage(),
                "Loi hien thi (neu co): " + page.getErrorMessage());
        assertEquals("Ban phim co Keychron K2 V2", page.getRowName("SP001"));
        assertEquals("1950000", page.getRowPriceDigits("SP001"));
        assertEquals(4, page.getRowCount());
        assertEquals(List.of("SP001", "SP002", "SP003", "SP004"), page.getRowCodes(), "Khong co dong trung ma");
    }
}
