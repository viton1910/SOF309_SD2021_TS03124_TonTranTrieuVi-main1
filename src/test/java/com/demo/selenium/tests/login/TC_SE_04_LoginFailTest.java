package com.demo.selenium.tests.login;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_04 - Dang nhap that bai (BR-AUTH-01). Loai: Negative.
 */
@DisplayName("TC_SE_04 - Dang nhap that bai")
class TC_SE_04_LoginFailTest extends SeleniumBase {

    static Stream<Arguments> invalidLogins() {
        return Stream.of(
                Arguments.of("(a) sai mat khau", "admin", "Sai@123", "Mat khau khong chinh xac"),
                Arguments.of("(b) tai khoan bi khoa", "lockeduser", "Lock@123", "Tai khoan da bi khoa"),
                Arguments.of("(c) de trong ca hai o", "", "", "Ten dang nhap va mat khau khong duoc de trong")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidLogins")
    @DisplayName("Dang nhap sai: o lai /login, hien loi, khong vao /products")
    void dangNhapThatBai(String label, String username, String password, String expectedError) {
        LoginPage page = new LoginPage(driver, baseUrl).open().loginExpectingError(username, password);
        shot("ket-qua");

        assertTrue(page.currentUrl().endsWith("/login"), "URL thuc te: " + page.currentUrl());
        assertEquals(expectedError, page.getErrorMessage());
        assertFalse(driver.findElements(org.openqa.selenium.By.id("welcome-user")).size() > 0,
                "Khong duoc co #welcome-user");
    }
}
