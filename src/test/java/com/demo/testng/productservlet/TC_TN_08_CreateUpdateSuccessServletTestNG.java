package com.demo.testng.productservlet;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * TC_TN_08 - Them moi va cap nhat san pham thanh cong (BR-PROD-02).
 * Loai: Positive. Group: regression.
 */
public class TC_TN_08_CreateUpdateSuccessServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "successCases")
    public Object[][] successCases() {
        return new Object[][]{
                // id, code, name, price, quantity, category, expectedSuccess, expectedSize
                {"", "SP005", "Cap sac Anker 65W", "650000", "20", "Phu kien",
                        "Them san pham thanh cong!", 5},
                {"1", "SP001", "Ban phim co Keychron K2 V2", "1950000", "12", "Phu kien",
                        "Cap nhat san pham thanh cong!", 4}
        };
    }

    @Test(dataProvider = "successCases", groups = {"regression"},
            description = "TC_TN_08 - ProductServlet.doPost them / cap nhat thanh cong")
    @SuppressWarnings("unchecked")
    public void themVaCapNhatThanhCong(String id, String code, String name, String price, String quantity,
                                       String category, String expectedSuccess, int expectedSize)
            throws Exception {
        loggedIn();
        param("id", id);
        param("code", code);
        param("name", name);
        param("price", price);
        param("quantity", quantity);
        param("category", category);

        new ProductServlet().doPost(req, resp);

        assertEquals(requestAttr("success"), expectedSuccess);
        assertRequestAttrNotSet("error");

        List<Product> products = (List<Product>) requestAttr("products");
        assertEquals(products.size(), expectedSize);
        assertTrue(products.stream().anyMatch(p -> p.getCode().equals(code)));

        Product stored = DataStore.getInstance().findProductByCode(code).orElseThrow();
        assertEquals(stored.getName(), name);
        assertEquals(stored.getPrice(), Double.parseDouble(price), 0.001);
        assertEquals(stored.getQuantity(), Integer.parseInt(quantity));
        assertEquals(stored.getCategory(), category);

        assertForwardedTo("/WEB-INF/views/products.jsp");
        assertNotRedirected();
    }
}
