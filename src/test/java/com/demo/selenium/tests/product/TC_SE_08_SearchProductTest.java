package com.demo.selenium.tests.product;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_SE_08 - Tim kiem san pham (BR-PROD-03). Loai: Positive.
 */
@DisplayName("TC_SE_08 - Tim kiem san pham")
class TC_SE_08_SearchProductTest extends SeleniumBase {

    @Test
    @DisplayName("Tim 'dell', 'phu kien', 'xyz', roi xoa trang de xem toan bo")
    void timKiem() {
        ProductPage page = loginAs("admin", "Admin@123");

        page.search("dell");
        shot("buoc2-dell");
        assertEquals(List.of("SP003"), page.getRowCodes(), "Buoc 2 - tim 'dell'");

        page.search("phu kien");
        shot("buoc3-phu-kien");
        assertEquals(List.of("SP001", "SP002"), page.getRowCodes(), "Buoc 3 - tim 'phu kien'");

        page.search("xyz");
        shot("buoc4-xyz");
        assertEquals(0, page.getRowCount(), "Buoc 4 - tim 'xyz' khong co ket qua");
        assertEquals("", page.getErrorMessage(), "Buoc 4 - khong duoc bao loi");

        page.search("");
        shot("buoc5-xoa-trang");
        assertEquals(List.of("SP001", "SP002", "SP003", "SP004"), page.getRowCodes(), "Buoc 5 - de trong");
    }
}
