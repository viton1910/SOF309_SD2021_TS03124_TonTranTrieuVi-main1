package com.demo.junit.authservice;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_01 - [EP] Dang nhap thanh cong voi tung vai tro (BR-AUTH-01). Loai: Positive.
 */
@DisplayName("TC_JU_01 - AuthService.login thanh cong theo tung vai tro")
class TC_JU_01_LoginSuccessTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @ParameterizedTest(name = "[{index}] {0} / {1} -> role {3}")
    @CsvSource({
            "admin, Admin@123, admin, ADMIN",
            "sinhvien, Sv@12345, sinhvien, USER"
    })
    @DisplayName("Dang nhap dung tai khoan active tra ve User dung")
    void loginThanhCong(String username, String password, String expectedUsername, String expectedRole) {
        User user = assertDoesNotThrow(() -> authService.login(username, password));

        assertNotNull(user);
        assertEquals(expectedUsername, user.getUsername());
        assertEquals(expectedRole, user.getRole());
        assertTrue(user.isActive());
    }
}
