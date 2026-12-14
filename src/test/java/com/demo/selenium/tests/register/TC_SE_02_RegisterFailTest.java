package com.demo.selenium.tests.register;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_02 - Dang ky that bai (BR-AUTH-02). Loai: Negative.
 */
@DisplayName("TC_SE_02 - Dang ky that bai")
class TC_SE_02_RegisterFailTest extends SeleniumBase {

    static Stream<Arguments> invalidRegistrations() {
        return Stream.of(
                Arguments.of("(a) username 3 ky tu", "abc", "abc@fpt.edu.vn", "Abc123", "Abc123",
                        "Username phai tu 4-20 ky tu (chi gom chu, so, dau _)"),
                Arguments.of("(b) trung username admin", "admin", "other@fpt.edu.vn", "Abc123", "Abc123",
                        "Username da ton tai"),
                Arguments.of("(c) xac nhan mat khau sai", "seluser02", "sel02@fpt.edu.vn", "Abc123", "Abc999",
                        "Xac nhan mat khau khong khop")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRegistrations")
    @DisplayName("Dang ky sai: o lai /register, hien loi, giu lai username va email")
    void dangKyThatBai(String label, String username, String email, String password, String confirm,
                       String expectedError) {
        RegisterPage page = new RegisterPage(driver, baseUrl).open()
                .registerExpectingError(username, email, password, confirm);
        shot("ket-qua");

        assertTrue(page.currentUrl().endsWith("/register"), "URL thuc te: " + page.currentUrl());
        assertEquals(expectedError, page.getErrorMessage());
        assertEquals(username, page.getUsernameValue());
        assertEquals(email, page.getEmailValue());
    }
}
