package com.demo.selenium.tests.register;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_01 - Dang ky thanh cong roi dang nhap bang tai khoan vua tao (BR-AUTH-02, BR-AUTH-01).
 * Loai: Positive.
 */
@DisplayName("TC_SE_01 - Dang ky thanh cong roi dang nhap")
class TC_SE_01_RegisterThenLoginTest extends SeleniumBase {

    @Test
    @DisplayName("Dang ky seluser01 -> /login?registered=true -> dang nhap -> /products")
    void dangKyRoiDangNhap() {
        RegisterPage registerPage = new RegisterPage(driver, baseUrl).open();

        LoginPage loginPage = registerPage.registerSuccessfully(
                "seluser01", "seluser01@fpt.edu.vn", "Abc123", "Abc123");
        shot("sau-dang-ky");

        assertTrue(loginPage.currentUrl().endsWith("/login?registered=true"),
                "URL thuc te: " + loginPage.currentUrl());
        assertEquals("Dang ky thanh cong! Vui long dang nhap.", loginPage.getSuccessMessage());

        ProductPage productPage = loginPage.loginSuccessfully("seluser01", "Abc123");
        shot("sau-dang-nhap");

        assertTrue(productPage.currentUrl().endsWith("/products"),
                "URL thuc te: " + productPage.currentUrl());
        assertEquals("Xin chao, seluser01", productPage.getWelcomeText());
    }
}
