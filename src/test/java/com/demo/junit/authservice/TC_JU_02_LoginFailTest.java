package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_02 - [EP+NEG] Dang nhap that bai: thieu thong tin, sai tai khoan, sai mat khau,
 * tai khoan bi khoa (BR-AUTH-01). Loai: Negative.
 */
@DisplayName("TC_JU_02 - AuthService.login that bai")
class TC_JU_02_LoginFailTest {

    private static final String MSG_BLANK = "Ten dang nhap va mat khau khong duoc de trong";
    private static final String MSG_NOT_FOUND = "Tai khoan khong ton tai";
    private static final String MSG_WRONG_PASSWORD = "Mat khau khong chinh xac";
    private static final String MSG_LOCKED = "Tai khoan da bi khoa";

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> invalidLogins() {
        return Stream.of(
                Arguments.of("(a) username rong", "", "Admin@123", IllegalArgumentException.class, MSG_BLANK),
                Arguments.of("(b) username null", null, "Admin@123", IllegalArgumentException.class, MSG_BLANK),
                Arguments.of("(c) password rong", "admin", "", IllegalArgumentException.class, MSG_BLANK),
                Arguments.of("(d) password null", "admin", null, IllegalArgumentException.class, MSG_BLANK),
                Arguments.of("(e) toan khoang trang", "   ", "   ", IllegalArgumentException.class, MSG_BLANK),
                Arguments.of("(f) tai khoan khong ton tai", "ghost_user", "Abc@1234", IllegalArgumentException.class, MSG_NOT_FOUND),
                Arguments.of("(g) sai mat khau", "admin", "Sai@123", IllegalArgumentException.class, MSG_WRONG_PASSWORD),
                Arguments.of("(h) sai hoa/thuong mat khau", "admin", "admin@123", IllegalArgumentException.class, MSG_WRONG_PASSWORD),
                Arguments.of("(i) tai khoan bi khoa", "lockeduser", "Lock@123", IllegalStateException.class, MSG_LOCKED)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidLogins")
    @DisplayName("Dang nhap khong hop le phai nem exception dung loai va thong bao")
    void loginThatBai(String label, String username, String password,
                      Class<? extends RuntimeException> expectedType, String expectedMessage) {
        RuntimeException ex = assertThrows(expectedType, () -> authService.login(username, password));

        assertTrue(ex.getMessage().contains(expectedMessage),
                "Thong bao thuc te: " + ex.getMessage());
    }
}
