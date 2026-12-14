package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.model.Media;
import com.demo.repository.DataStore;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/**
 * Lop nen cho moi test Selenium:
 *  - khoi dong Tomcat nhung (1 lan cho ca JVM) va reset DataStore truoc MOI test / MOI dong du lieu;
 *  - mo trinh duyet Chrome moi cho moi lan chay (session sach, nhu "mo trinh duyet moi");
 *  - chup anh vao target/screenshots/ (sau moi lan chay + cac buoc quan trong).
 *
 * Tuy chon: -Dheadless=true de chay Chrome khong hien cua so.
 */
@ExtendWith(ScreenshotExtension.class)
public abstract class SeleniumBase {

    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");

    protected WebDriver driver;
    protected String baseUrl;
    private String currentName = "test";
    private ExtentTest extentTest;

    @BeforeAll
    static void startServer() throws Exception {
        EmbeddedServer.start();
    }

    @BeforeEach
    void setUpBase(TestInfo info) {
        DataStore.getInstance().reset();
        baseUrl = EmbeddedServer.baseUrl();
        currentName = sanitize(info.getDisplayName());
        extentTest = ExtentManager.get().createTest(
                getClass().getSimpleName() + " " + info.getDisplayName());

        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900", "--remote-allow-origins=*");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDownBase() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    // ---------- Tien ich dung chung cho test ----------

    /** Mo /login, dang nhap thanh cong va tra ve trang san pham. */
    protected ProductPage loginAs(String username, String password) {
        return new LoginPage(driver, baseUrl).open().loginSuccessfully(username, password);
    }

    /** Chup anh o mot buoc quan trong: target/screenshots/<TC>_<dong>_<buoc>.png */
    protected void shot(String step) {
        String base64 = takeScreenshot(sanitize(step));
        if (base64 != null) {
            extentTest.info("Buoc: " + step, media(base64));
        }
    }

    /** Ghi ket qua cuoi cung vao Extent Report kem anh chup (goi tu ScreenshotExtension). */
    void reportResult(Throwable failure) {
        String base64 = takeScreenshot(failure == null ? "RESULT_PASS" : "RESULT_FAIL");
        if (failure == null) {
            if (base64 != null) {
                extentTest.pass("Test dat (PASS)", media(base64));
            } else {
                extentTest.pass("Test dat (PASS)");
            }
        } else {
            extentTest.fail(failure);
            if (base64 != null) {
                extentTest.fail("Anh man hinh khi that bai", media(base64));
            }
        }
    }

    /** Chup anh, luu file vao target/screenshots/ va tra ve du lieu base64 (null neu khong chup duoc). */
    private String takeScreenshot(String label) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            TakesScreenshot camera = (TakesScreenshot) driver;
            File source = camera.getScreenshotAs(OutputType.FILE);
            String fileName = getClass().getSimpleName() + "_" + currentName + "_" + label + ".png";
            Files.copy(source.toPath(), SCREENSHOT_DIR.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return Base64.getEncoder().encodeToString(Files.readAllBytes(source.toPath()));
        } catch (IOException | RuntimeException e) {
            System.err.println("Khong chup duoc anh man hinh: " + e.getMessage());
            return null;
        }
    }

    private static Media media(String base64) {
        return MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build();
    }

    private static String sanitize(String text) {
        String cleaned = text.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return cleaned.length() > 50 ? cleaned.substring(0, 50) : cleaned;
    }
}
