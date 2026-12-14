package com.demo.selenium.tests.login;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_03 - Dang nhap thanh cong voi tung vai tro (BR-AUTH-01). Loai: Positive.
 */
@DisplayName("TC_SE_03 - Dang nhap thanh cong")
class TC_SE_03_LoginSuccessTest extends SeleniumBase {

    @ParameterizedTest(name = "[{index}] {0} / {1}")
    @CsvSource({
            "admin, Admin@123, 'Xin chao, admin'",
            "sinhvien, Sv@12345, 'Xin chao, sinhvien'"
    })
    @DisplayName("Dang nhap dung: chuyen sang /products, co loi chao va nut dang xuat")
    void dangNhapThanhCong(String username, String password, String expectedWelcome) {
        ProductPage page = new LoginPage(driver, baseUrl).open().loginSuccessfully(username, password);
        shot("sau-dang-nhap");

        assertTrue(page.currentUrl().endsWith("/products"), "URL thuc te: " + page.currentUrl());
        assertEquals(expectedWelcome, page.getWelcomeText());
        assertTrue(page.isLogoutButtonDisplayed(), "Phai co nut #btn-logout");
    }
}
