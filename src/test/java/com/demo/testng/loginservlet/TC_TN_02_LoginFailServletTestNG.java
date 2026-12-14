package com.demo.testng.loginservlet;

import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;

/**
 * TC_TN_02 - Login that bai -> quay lai trang login, giu lai username (BR-AUTH-01).
 * Loai: Negative. Group: smoke, regression.
 */
public class TC_TN_02_LoginFailServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][]{
                // username, password, expectedError
                {"admin", "Sai@123", "Mat khau khong chinh xac"},
                {"lockeduser", "Lock@123", "Tai khoan da bi khoa"},
                {"", "", "Ten dang nhap va mat khau khong duoc de trong"},
                {"ghost_user", "Abc@1234", "Tai khoan khong ton tai"}
        };
    }

    @Test(dataProvider = "invalidLogins", groups = {"smoke", "regression"},
            description = "TC_TN_02 - LoginServlet.doPost dang nhap that bai -> forward login.jsp")
    public void loginThatBai(String username, String password, String expectedError) throws Exception {
        param("username", username);
        param("password", password);

        new LoginServlet().doPost(req, resp);

        assertEquals(requestAttr("error"), expectedError);
        assertEquals(requestAttr("username"), username);
        assertForwardedTo("/WEB-INF/views/login.jsp");
        assertNotRedirected();
        // Khong luu currentUser vao session (va khong tao session moi)
        verify(session, never()).setAttribute(org.mockito.ArgumentMatchers.eq("currentUser"), any());
        verify(req, never()).getSession(anyBoolean());
    }
}
