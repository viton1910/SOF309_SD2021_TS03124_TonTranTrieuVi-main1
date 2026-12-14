package com.demo.selenium.tests.login;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_05 - Chan truy cap /products khi chua dang nhap va sau khi dang xuat (BR-PROD-01).
 * Loai: Negative.
 */
@DisplayName("TC_SE_05 - Chan /products khi chua dang nhap / sau dang xuat")
class TC_SE_05_ProductsGuardTest extends SeleniumBase {

    @Test
    @DisplayName("Truy cap truc tiep /products -> /login; dang xuat roi vao lai -> /login")
    void chanTruyCap() {
        // Buoc 1: trinh duyet moi, vao thang /products
        ProductPage products = new ProductPage(driver, baseUrl).open();
        products.waitForUrlContaining("/login");
        shot("buoc1-chua-dang-nhap");
        assertTrue(products.currentUrl().endsWith("/login"), "Buoc 1 - URL thuc te: " + products.currentUrl());
        assertTrue(new LoginPage(driver, baseUrl).isLoginFormDisplayed(), "Buoc 1 - phai thay #login-form");

        // Buoc 2: dang nhap
        ProductPage afterLogin = new LoginPage(driver, baseUrl).loginSuccessfully("admin", "Admin@123");
        assertTrue(afterLogin.currentUrl().endsWith("/products"), "Buoc 2 - URL thuc te: " + afterLogin.currentUrl());

        // Buoc 3: dang xuat
        LoginPage afterLogout = afterLogin.logout();
        shot("buoc3-sau-dang-xuat");
        assertTrue(afterLogout.currentUrl().endsWith("/login"), "Buoc 3 - URL thuc te: " + afterLogout.currentUrl());

        // Buoc 4: vao lai /products khi session da huy
        ProductPage again = new ProductPage(driver, baseUrl).open();
        again.waitForUrlContaining("/login");
        shot("buoc4-vao-lai-products");
        assertTrue(again.currentUrl().endsWith("/login"), "Buoc 4 - URL thuc te: " + again.currentUrl());
        assertTrue(new LoginPage(driver, baseUrl).isLoginFormDisplayed(), "Buoc 4 - phai thay #login-form");
    }
}
