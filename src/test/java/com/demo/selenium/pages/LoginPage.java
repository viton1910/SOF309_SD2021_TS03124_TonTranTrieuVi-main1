package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object cho trang /login. */
public class LoginPage extends BasePage {

    private static final By FORM = By.id("login-form");
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By BTN_LOGIN = By.id("btn-login");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        open("/login");
        return this;
    }

    public LoginPage fillCredentials(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        return this;
    }

    public void clickLogin() {
        click(BTN_LOGIN);
    }

    /** Dang nhap dung: cho toi khi server redirect sang /products. */
    public ProductPage loginSuccessfully(String username, String password) {
        fillCredentials(username, password).clickLogin();
        waitForUrlContaining("/products");
        return new ProductPage(driver, baseUrl);
    }

    /** Dang nhap sai/thieu: o lai trang /login va hien thong bao loi. */
    public LoginPage loginExpectingError(String username, String password) {
        fillCredentials(username, password).clickLogin();
        return this;
    }

    public boolean isLoginFormDisplayed() {
        return exists(FORM) && driver.findElement(FORM).isDisplayed();
    }

    public String getErrorMessage() {
        return textOrEmpty(ERROR_MSG);
    }

    public String getSuccessMessage() {
        return textOrEmpty(SUCCESS_MSG);
    }
}
