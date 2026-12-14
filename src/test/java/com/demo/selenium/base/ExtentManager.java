package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Tao 1 ExtentReports duy nhat cho ca lan chay Selenium.
 * Bao cao: target/extent-reports/selenium-report.html (anh chup duoc nhung truc tiep dang base64).
 */
public final class ExtentManager {

    private static final String REPORT_PATH = "target/extent-reports/selenium-report.html";
    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports get() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Mini Shop - Selenium Report");
            spark.config().setReportName("Mini Shop - Selenium E2E (Register / Login / Products)");
            spark.config().setEncoding("utf-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Browser", "Chrome");
            extent.setSystemInfo("Headless", String.valueOf(Boolean.getBoolean("headless")));
            extent.setSystemInfo("Java", System.getProperty("java.version"));

            // Ghi file khi JVM test ket thuc
            Runtime.getRuntime().addShutdownHook(new Thread(extent::flush));
        }
        return extent;
    }
}
