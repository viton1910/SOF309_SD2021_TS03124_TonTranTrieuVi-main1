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
 * TC_TN_09 - Gui du lieu san pham khong hop le -> bao loi, khong thay doi du lieu (BR-PROD-02).
 * Loai: Negative. Group: regression.
 * Bo gia tri mac dinh hop le: code=SP005, name=Cap sac Anker 65W, price=650000, quantity=20,
 * category=Phu kien; moi dong chi doi truong duoc neu.
 */
public class TC_TN_09_InvalidDataServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "invalidCases")
    public Object[][] invalidCases() {
        return new Object[][]{
                // code, price, quantity, expectedError
                {"SP005", "abc", "20", "Gia hoac so luong phai la so hop le"},
                {"SP005", "650000", "abc", "Gia hoac so luong phai la so hop le"},
                {"SP005", "0", "20", "Gia san pham phai lon hon 0 va <= 1 ty"},
                {"SP001", "650000", "20", "Ma san pham da ton tai: SP001"}
        };
    }

    @Test(dataProvider = "invalidCases", groups = {"regression"},
            description = "TC_TN_09 - ProductServlet.doPost du lieu khong hop le -> bao loi")
    @SuppressWarnings("unchecked")
    public void duLieuKhongHopLe(String code, String price, String quantity, String expectedError)
            throws Exception {
        loggedIn();
        param("id", "");
        param("code", code);
        param("name", "Cap sac Anker 65W");
        param("price", price);
        param("quantity", quantity);
        param("category", "Phu kien");

        new ProductServlet().doPost(req, resp);

        assertEquals(requestAttr("error"), expectedError);
        assertRequestAttrNotSet("success");

        List<Product> products = (List<Product>) requestAttr("products");
        assertEquals(products.size(), 4);
        assertEquals(DataStore.getInstance().getProducts().size(), 4, "So san pham phai giu nguyen");
        assertTrue(DataStore.getInstance().findProductByCode("SP005").isEmpty());

        assertForwardedTo("/WEB-INF/views/products.jsp");
        assertNotRedirected();
    }
}
