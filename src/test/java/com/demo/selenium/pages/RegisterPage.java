package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object cho trang /register. */
public class RegisterPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM_PASSWORD = By.id("confirmPassword");
    private static final By BTN_REGISTER = By.id("btn-register");
    private static final By ERROR_MSG = By.id("error-msg");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage open() {
        open("/register");
        return this;
    }

    public RegisterPage fillForm(String username, String email, String password, String confirmPassword) {
        type(USERNAME, username);
        type(EMAIL, email);
        type(PASSWORD, password);
        type(CONFIRM_PASSWORD, confirmPassword);
        return this;
    }

    public void clickRegister() {
        click(BTN_REGISTER);
    }

    /** Dang ky dung: cho toi khi server redirect sang /login?registered=true. */
    public LoginPage registerSuccessfully(String username, String email, String password, String confirmPassword) {
        fillForm(username, email, password, confirmPassword).clickRegister();
        waitForUrlContaining("/login");
        return new LoginPage(driver, baseUrl);
    }

    /** Dang ky sai: o lai trang /register va hien thong bao loi. */
    public RegisterPage registerExpectingError(String username, String email, String password, String confirmPassword) {
        fillForm(username, email, password, confirmPassword).clickRegister();
        return this;
    }

    public String getErrorMessage() {
        return textOrEmpty(ERROR_MSG);
    }

    public String getUsernameValue() {
        return valueOf(USERNAME);
    }

    public String getEmailValue() {
        return valueOf(EMAIL);
    }
}
