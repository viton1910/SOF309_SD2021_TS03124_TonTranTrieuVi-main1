package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/** Page Object cho trang /products (danh sach, tim kiem, them / sua / xoa). */
public class ProductPage extends BasePage {

    private static final By WELCOME = By.id("welcome-user");
    private static final By BTN_LOGOUT = By.id("btn-logout");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By ERROR_MSG = By.id("error-msg");

    private static final By CODE = By.id("product-code");
    private static final By NAME = By.id("product-name");
    private static final By PRICE = By.id("product-price");
    private static final By QUANTITY = By.id("product-quantity");
    private static final By CATEGORY = By.id("product-category");
    private static final By BTN_SAVE = By.id("btn-save");

    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By BTN_SEARCH = By.id("btn-search");
    private static final By ROWS = By.cssSelector("#product-table tbody tr");

    public ProductPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public ProductPage open() {
        open("/products");
        return this;
    }

    // ---------- Phien lam viec ----------

    public String getWelcomeText() {
        return textOrEmpty(WELCOME);
    }

    public boolean isWelcomeDisplayed() {
        return exists(WELCOME);
    }

    public boolean isLogoutButtonDisplayed() {
        return exists(BTN_LOGOUT) && driver.findElement(BTN_LOGOUT).isDisplayed();
    }

    public LoginPage logout() {
        click(BTN_LOGOUT);
        waitForUrlContaining("/login");
        return new LoginPage(driver, baseUrl);
    }

    // ---------- Form them / sua ----------

    /** Dien day du form (dung cho them moi). */
    public ProductPage fillForm(String code, String name, String price, String quantity, String category) {
        type(CODE, code);
        setName(name);
        setPrice(price);
        type(QUANTITY, quantity);
        type(CATEGORY, category);
        return this;
    }

    public ProductPage setName(String name) {
        type(NAME, name);
        return this;
    }

    public ProductPage setPrice(String price) {
        type(PRICE, price);
        return this;
    }

    public ProductPage setCode(String code) {
        type(CODE, code);
        return this;
    }

    public ProductPage setQuantity(String quantity) {
        type(QUANTITY, quantity);
        return this;
    }

    public ProductPage clickSave() {
        click(BTN_SAVE);
        return this;
    }

    // ---------- Tim kiem, sua, xoa ----------

    public ProductPage search(String keyword) {
        type(SEARCH_INPUT, keyword);
        click(BTN_SEARCH);
        return this;
    }

    public ProductPage clickEdit(int id) {
        click(By.id("btn-edit-" + id));
        return this;
    }

    public ProductPage clickDelete(int id) {
        click(By.id("btn-delete-" + id));
        return this;
    }

    // ---------- Doc ket qua ----------

    public String getSuccessMessage() {
        return textOrEmpty(SUCCESS_MSG);
    }

    public String getErrorMessage() {
        return textOrEmpty(ERROR_MSG);
    }

    public int getRowCount() {
        return driver.findElements(ROWS).size();
    }

    /** Ma san pham cua cac dong, theo thu tu hien thi (thuoc tinh data-product-code). */
    public List<String> getRowCodes() {
        return driver.findElements(ROWS).stream()
                .map(row -> row.getDomAttribute("data-product-code"))
                .collect(Collectors.toList());
    }

    public boolean hasRow(String code) {
        return exists(rowOf(code));
    }

    public String getRowName(String code) {
        return cell(code, 3);
    }

    /** Gia hien thi, chi giu chu so (khong phu thuoc dau phan cach theo locale cua trinh duyet). */
    public String getRowPriceDigits(String code) {
        return cell(code, 4).replaceAll("\\D", "");
    }

    private By rowOf(String code) {
        return By.cssSelector("tr[data-product-code='" + code + "']");
    }

    private String cell(String code, int columnIndex) {
        WebElement row = driver.findElement(rowOf(code));
        return row.findElement(By.cssSelector("td:nth-child(" + columnIndex + ")")).getText().trim();
    }
}
