package com.demo.testng.registerservlet;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * TC_TN_03 - Dang ky hop le redirect /login?registered=true (BR-AUTH-02).
 * Loai: Positive. Group: smoke, regression.
 */
public class TC_TN_03_RegisterSuccessServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "validRegistrations")
    public Object[][] validRegistrations() {
        return new Object[][]{
                // username, email, password, confirmPassword
                {"newuser_01", "new01@fpt.edu.vn", "Abc123", "Abc123"}
        };
    }

    @Test(dataProvider = "validRegistrations", groups = {"smoke", "regression"},
            description = "TC_TN_03 - RegisterServlet.doPost hop le -> redirect /login?registered=true")
    public void registerHopLe(String username, String email, String password, String confirm) throws Exception {
        param("username", username);
        param("email", email);
        param("password", password);
        param("confirmPassword", confirm);

        new RegisterServlet().doPost(req, resp);

        assertRedirectedTo("/login?registered=true");
        assertNotForwarded();

        assertEquals(DataStore.getInstance().getUsers().size(), 4);
        User created = DataStore.getInstance().findUserByUsername(username).orElseThrow();
        assertEquals(created.getRole(), "USER");
        assertTrue(created.isActive());
    }
}
