package com.demo.testng.productservlet;

import com.demo.model.Product;
import com.demo.servlet.ProductServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

/**
 * TC_TN_07 - Xoa san pham qua action=delete (BR-PROD-03).
 * Loai: Positive + Negative. Group: regression.
 */
public class TC_TN_07_DeleteServletTestNG extends BaseServletTestNG {

    private static final String SUCCESS = "Xoa san pham thanh cong!";

    @DataProvider(name = "deleteCases")
    public Object[][] deleteCases() {
        return new Object[][]{
                // id, expectedAttrName, expectedMessage, expectedRemaining
                {"1", "success", SUCCESS, 3},
                {"999", "error", "Khong tim thay san pham de xoa", 4},
                {"abc", "error", "ID san pham khong hop le", 4}
        };
    }

    @Test(dataProvider = "deleteCases", groups = {"regression"},
            description = "TC_TN_07 - ProductServlet.doGet action=delete")
    @SuppressWarnings("unchecked")
    public void xoaSanPham(String id, String expectedAttr, String expectedMessage,
                           int expectedRemaining) throws Exception {
        loggedIn();
        param("action", "delete");
        param("id", id);

        new ProductServlet().doGet(req, resp);

        assertEquals(requestAttr(expectedAttr), expectedMessage);
        assertRequestAttrNotSet("success".equals(expectedAttr) ? "error" : "success");

        List<Product> products = (List<Product>) requestAttr("products");
        assertEquals(products.size(), expectedRemaining);

        assertForwardedTo("/WEB-INF/views/products.jsp");
        assertNotRedirected();
    }
}
