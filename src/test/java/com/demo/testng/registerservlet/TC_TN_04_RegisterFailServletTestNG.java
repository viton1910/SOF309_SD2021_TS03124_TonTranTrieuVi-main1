package com.demo.testng.registerservlet;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/**
 * TC_TN_04 - Dang ky that bai -> bao loi, giu lai du lieu da nhap (BR-AUTH-02).
 * Loai: Negative. Group: regression.
 */
public class TC_TN_04_RegisterFailServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "invalidRegistrations")
    public Object[][] invalidRegistrations() {
        return new Object[][]{
                // username, email, password, confirmPassword, expectedError
                {"admin", "x@fpt.edu.vn", "Abc123", "Abc123", "Username da ton tai"},
                {"newuser_02", "n2@fpt.edu.vn", "Abc123", "Abc999", "Xac nhan mat khau khong khop"},
                {"abc", "n3@fpt.edu.vn", "Abc123", "Abc123", "Username phai tu 4-20 ky tu (chi gom chu, so, dau _)"}
        };
    }

    @Test(dataProvider = "invalidRegistrations", groups = {"regression"},
            description = "TC_TN_04 - RegisterServlet.doPost that bai -> forward register.jsp")
    public void registerThatBai(String username, String email, String password, String confirm,
                                String expectedError) throws Exception {
        param("username", username);
        param("email", email);
        param("password", password);
        param("confirmPassword", confirm);

        new RegisterServlet().doPost(req, resp);

        assertEquals(requestAttr("error"), expectedError);
        assertEquals(requestAttr("username"), username);
        assertEquals(requestAttr("email"), email);
        assertForwardedTo("/WEB-INF/views/register.jsp");
        assertNotRedirected();
        assertEquals(DataStore.getInstance().getUsers().size(), 3, "So user phai giu nguyen");
    }
}
