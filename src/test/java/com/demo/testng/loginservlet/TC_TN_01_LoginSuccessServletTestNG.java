package com.demo.testng.loginservlet;

import com.demo.model.User;
import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * TC_TN_01 - Login hop le redirect /products (BR-AUTH-01).
 * Loai: Positive. Group: smoke, regression.
 */
public class TC_TN_01_LoginSuccessServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "validLogins")
    public Object[][] validLogins() {
        return new Object[][]{
                // username, password, expectedRole
                {"admin", "Admin@123", "ADMIN"},
                {"sinhvien", "Sv@12345", "USER"}
        };
    }

    @Test(dataProvider = "validLogins", groups = {"smoke", "regression"},
            description = "TC_TN_01 - LoginServlet.doPost dang nhap hop le -> redirect /products")
    public void loginHopLe(String username, String password, String expectedRole) throws Exception {
        param("username", username);
        param("password", password);

        new LoginServlet().doPost(req, resp);

        ArgumentCaptor<Object> userCaptor = ArgumentCaptor.forClass(Object.class);
        verify(session).setAttribute(org.mockito.ArgumentMatchers.eq("currentUser"), userCaptor.capture());
        User saved = (User) userCaptor.getValue();
        assertEquals(saved.getUsername(), username);
        assertEquals(saved.getRole(), expectedRole);
        assertTrue(saved.isActive());

        assertRedirectedTo("/products");
        assertNotForwarded();
    }
}
