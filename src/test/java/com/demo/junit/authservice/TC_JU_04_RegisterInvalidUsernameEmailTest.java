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
 * TC_JU_04 - [EP+BVA+NEG] Dang ky that bai do username hoac email khong hop le (BR-AUTH-02).
 * Dong username dung email + mat khau hop le; dong email dung username hop le. Loai: Negative.
 */
@DisplayName("TC_JU_04 - AuthService.register that bai: username / email khong hop le")
class TC_JU_04_RegisterInvalidUsernameEmailTest {

    private static final String MSG_USERNAME = "Username phai tu 4-20 ky tu (chi gom chu, so, dau _)";
    private static final String MSG_EMAIL = "Email khong dung dinh dang";
    private static final String VALID_EMAIL = "u1@fpt.edu.vn";
    private static final String VALID_USERNAME = "testuser1";
    private static final String VALID_PASSWORD = "Abc123";

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of("(a) username 3 ky tu", "abc", VALID_EMAIL, MSG_USERNAME),
                Arguments.of("(b) username 21 ky tu", "aaaaaaaaaaaaaaaaaaaaa", VALID_EMAIL, MSG_USERNAME),
                Arguments.of("(c) username co khoang trang", "user name", VALID_EMAIL, MSG_USERNAME),
                Arguments.of("(d) username co dau -", "user-01", VALID_EMAIL, MSG_USERNAME),
                Arguments.of("(e) username rong", "", VALID_EMAIL, MSG_USERNAME),
                Arguments.of("(f) email 'abc'", VALID_USERNAME, "abc", MSG_EMAIL),
                Arguments.of("(g) email 'abc@'", VALID_USERNAME, "abc@", MSG_EMAIL),
                Arguments.of("(h) email 'abc@fpt'", VALID_USERNAME, "abc@fpt", MSG_EMAIL),
                Arguments.of("(i) email '@fpt.edu.vn'", VALID_USERNAME, "@fpt.edu.vn", MSG_EMAIL),
                Arguments.of("(j) email co khoang trang", VALID_USERNAME, "a b@fpt.edu.vn", MSG_EMAIL),
                Arguments.of("(k) email rong", VALID_USERNAME, "", MSG_EMAIL)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputs")
    @DisplayName("Username/email sai phai bi tu choi va khong tao user moi")
    void registerThatBai(String label, String username, String email, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, email, VALID_PASSWORD, VALID_PASSWORD));

        assertTrue(ex.getMessage().contains(expectedMessage),
                "Thong bao thuc te: " + ex.getMessage());
        assertEquals(3, DataStore.getInstance().getUsers().size(), "So user phai giu nguyen");
    }
}
