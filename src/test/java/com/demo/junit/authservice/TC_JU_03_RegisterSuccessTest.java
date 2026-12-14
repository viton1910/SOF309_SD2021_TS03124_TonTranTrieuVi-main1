package com.demo.junit.authservice;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_03 - [EP+BVA] Dang ky thanh cong, gom cac gia tri bien hop le (BR-AUTH-02). Loai: Positive.
 */
@DisplayName("TC_JU_03 - AuthService.register thanh cong")
class TC_JU_03_RegisterSuccessTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> validRegistrations() {
        return Stream.of(
                Arguments.of("(a) mat khau 6 ky tu - bien duoi",
                        "newuser_01", "new01@fpt.edu.vn", "Abc123"),
                Arguments.of("(b) username 4 ky tu - bien duoi",
                        "abcd", "b@fpt.edu.vn", "Abc123"),
                Arguments.of("(c) username 20 + mat khau 20 ky tu - bien tren",
                        "aaaaaaaaaaaaaaaaaaaa", "c@fpt.edu.vn", "Abcdefghij0123456789"),
                Arguments.of("(d) username co dau _, chu + so",
                        "Mix_User9", "d@fpt.edu.vn", "Pass1234")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRegistrations")
    @DisplayName("Dang ky hop le tao user USER/active va dang nhap lai duoc")
    void registerThanhCong(String label, String username, String email, String password) {
        User created = assertDoesNotThrow(() -> authService.register(username, email, password, password));

        assertNotNull(created);
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertEquals(4, created.getId());
        assertEquals(4, DataStore.getInstance().getUsers().size());

        User loggedIn = assertDoesNotThrow(() -> authService.login(username, password));
        assertEquals(username, loggedIn.getUsername());
    }
}
