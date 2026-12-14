package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_05 - [EP+BVA+NEG] Dang ky that bai: mat khau, xac nhan mat khau, trung username / email
 * (khong phan biet hoa/thuong) (BR-AUTH-02). Loai: Negative.
 */
@DisplayName("TC_JU_05 - AuthService.register that bai: mat khau / xac nhan / trung lap")
class TC_JU_05_RegisterInvalidPasswordDuplicateTest {

    private static final String MSG_PASSWORD = "Mat khau phai tu 6-20 ky tu, chua it nhat 1 chu hoa va 1 chu so";
    private static final String MSG_CONFIRM = "Xac nhan mat khau khong khop";
    private static final String MSG_USERNAME_EXISTS = "Username da ton tai";
    private static final String MSG_EMAIL_EXISTS = "Email da duoc su dung";
    private static final String USERNAME = "testuser1";
    private static final String EMAIL = "t1@fpt.edu.vn";

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of("(a) mat khau 5 ky tu", USERNAME, EMAIL, "Ab123", "Ab123", MSG_PASSWORD),
                Arguments.of("(b) mat khau 21 ky tu", USERNAME, EMAIL,
                        "Abcdefghij01234567890", "Abcdefghij01234567890", MSG_PASSWORD),
                Arguments.of("(c) mat khau khong chu hoa", USERNAME, EMAIL, "abc123", "abc123", MSG_PASSWORD),
                Arguments.of("(d) mat khau khong chu so", USERNAME, EMAIL, "Abcdef", "Abcdef", MSG_PASSWORD),
                Arguments.of("(e) mat khau null", USERNAME, EMAIL, null, null, MSG_PASSWORD),
                Arguments.of("(f) xac nhan mat khau sai", USERNAME, EMAIL, "Abc123", "Abc124", MSG_CONFIRM),
                Arguments.of("(g) trung username (ADMIN ~ admin)", "ADMIN", "other@fpt.edu.vn",
                        "Abc123", "Abc123", MSG_USERNAME_EXISTS),
                Arguments.of("(h) trung email (ADMIN@minishop.vn ~ admin@minishop.vn)", "newuser2", "ADMIN@minishop.vn",
                        "Abc123", "Abc123", MSG_EMAIL_EXISTS)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputs")
    @DisplayName("Mat khau / xac nhan / trung lap sai phai bi tu choi va khong tao user moi")
    void registerThatBai(String label, String username, String email, String password,
                         String confirmPassword, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword));

        assertTrue(ex.getMessage().contains(expectedMessage),
                "Thong bao thuc te: " + ex.getMessage());
        assertEquals(3, DataStore.getInstance().getUsers().size(), "So user phai giu nguyen");
    }
}
