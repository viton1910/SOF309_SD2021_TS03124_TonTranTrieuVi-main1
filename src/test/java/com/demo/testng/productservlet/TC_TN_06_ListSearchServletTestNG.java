package com.demo.testng.productservlet;

import com.demo.model.Product;
import com.demo.servlet.ProductServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.testng.Assert.assertEquals;

/**
 * TC_TN_06 - Xem danh sach va tim kiem khi da dang nhap (BR-PROD-01, BR-PROD-03).
 * Loai: Positive. Group: smoke, regression.
 */
public class TC_TN_06_ListSearchServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "searchCases")
    public Object[][] searchCases() {
        return new Object[][]{
                // keyword, expectedCodes
                {null, "SP001,SP002,SP003,SP004"},
                {"dell", "SP003"}
        };
    }

    @Test(dataProvider = "searchCases", groups = {"smoke", "regression"},
            description = "TC_TN_06 - ProductServlet.doGet khi da dang nhap -> forward products.jsp")
    @SuppressWarnings("unchecked")
    public void xemVaTimKiem(String keyword, String expectedCodes) throws Exception {
        loggedIn();
        param("keyword", keyword);

        new ProductServlet().doGet(req, resp);

        List<Product> products = (List<Product>) requestAttr("products");
        String actualCodes = products.stream().map(Product::getCode).collect(Collectors.joining(","));
        assertEquals(actualCodes, expectedCodes);
        assertEquals(requestAttr("keyword"), keyword);

        assertForwardedTo("/WEB-INF/views/products.jsp");
        assertNotRedirected();
    }
}
