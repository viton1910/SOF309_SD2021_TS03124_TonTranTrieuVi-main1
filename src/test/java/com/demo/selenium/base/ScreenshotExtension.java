package com.demo.selenium.base;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Sau moi lan chay: chup anh (target/screenshots/..._RESULT_PASS|FAIL.png) va ghi ket qua vao Extent Report.
 * Chay TRUOC @AfterEach (luc do driver con song) nen anh phan anh dung trang thai trinh duyet khi test ket thuc.
 */
public class ScreenshotExtension implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Object instance = context.getRequiredTestInstance();
        if (instance instanceof SeleniumBase base) {
            base.reportResult(context.getExecutionException().orElse(null));
        }
    }
}
