package com.demo.testng.productservlet;

import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * TC_TN_05 - Truy cap /products khi chua dang nhap phai bi chan, ca GET lan POST (BR-PROD-01).
 * Loai: Negative. Group: regression.
 *
 * Luu y: Expected suy ra tu BUSINESS_RULES.md. Dong (b) (doPost) se FAIL neu ProductServlet.doPost
 * khong kiem tra dang nhap.
 */
public class TC_TN_05_AuthGuardServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "unauthenticatedRequests")
    public Object[][] unauthenticatedRequests() {
        return new Object[][]{
                // label, method, sessionKind
                {"(a) doGet, getSession(false) == null", "GET", "NO_SESSION"},
                {"(b) doPost, getSession(false) == null, du lieu hop le", "POST", "NO_SESSION"},
                {"(c) doGet, session ton tai nhung currentUser == null", "GET", "NO_USER"}
        };
    }

    @Test(dataProvider = "unauthenticatedRequests", groups = {"regression"},
            description = "TC_TN_05 - ProductServlet chan truy cap khi chua dang nhap")
    public void chanKhiChuaDangNhap(String label, String method, String sessionKind) throws Exception {
        if ("NO_SESSION".equals(sessionKind)) {
            noSession();
        } else {
            sessionWithoutUser();
        }

        ProductServlet servlet = new ProductServlet();
        if ("POST".equals(method)) {
            param("code", "SP005");
            param("name", "Cap sac Anker 65W");
            param("price", "650000");
            param("quantity", "20");
            param("category", "Phu kien");
            servlet.doPost(req, resp);
        } else {
            servlet.doGet(req, resp);
        }

        assertRedirectedTo("/login");
        assertNotForwarded();

        assertEquals(DataStore.getInstance().getProducts().size(), 4, "So san pham phai giu nguyen");
        assertTrue(DataStore.getInstance().findProductByCode("SP005").isEmpty(),
                "SP005 khong duoc them khi chua dang nhap");
    }
}
