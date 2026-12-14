# BÁO CÁO KẾT QUẢ KIỂM THỬ (`test-report.md`)

> Tổng hợp kết quả chạy thực tế của 3 bộ test và vị trí các file report (Yêu cầu 3). Chi tiết từng test case: [`testcase.md`](testcase.md). Chi tiết lỗi: [`bug-report.md`](bug-report.md).
> Môi trường: Windows 10, Java 17, Maven 3.9, Chrome (Selenium chạy `-Dheadless=true`). Dữ liệu được `DataStore.reset()` trước mỗi lượt chạy.

## 1. Kết quả tổng hợp

| Bộ test | Lệnh chạy | Test case | Lượt chạy (dòng dữ liệu) | Pass | Fail | Test case Fail |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **JUnit 5** (Service) | `mvn test -Pjunit` | 15 | 97 | 94 | 3 | TC_JU_14 (dòng a, b, f) → BUG-01 |
| **TestNG** (Servlet) | `mvn test -Ptestng` | 9 | 24 | 23 | 1 | TC_TN_05 (dòng b) → BUG-02 |
| ↳ group `smoke` | `mvn test -Ptestng -Dgroups=smoke` | 4 (TC_TN_01, 02, 03, 06) | 9 | 9 | 0 | — |
| **Selenium** (E2E UI) | `mvn test -Pselenium -Dheadless=true` | 10 | 18 | 17 | 1 | TC_SE_09 → BUG-03 |
| **Tổng** | | **34** | **139** | **134** | **5** | **3 test case Fail** (31 Pass) |

Quy ước: một test case chỉ **Pass** khi mọi dòng dữ liệu của nó Pass. Cả 3 lỗi đều do **code DEV sai so với `BUSINESS_RULES.md`**, không phải do test (xem `bug-report.md`).

## 2. Bảng trình bày / bảo vệ (Yêu cầu 4)

| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | 15 TC (TC_JU_01–15) | 9 TC (TC_TN_01–09); 4 TC thuộc group `smoke` | 10 TC (TC_SE_01–10): Register 2, Login 3, CRUD + Search 5 |
| **Các class đã code** | `src/test/java/com/demo/junit/{authservice,productservice,discountservice}/TC_JU_xx_*Test.java` (mỗi TC một file) | `src/test/java/com/demo/testng/{loginservlet,registerservlet,productservlet}/TC_TN_xx_*ServletTestNG.java` + `BaseServletTestNG` + `testng.xml` | `selenium/pages/` (`LoginPage`, `RegisterPage`, `ProductPage`, `BasePage`) + `selenium/tests/{register,login,product}/TC_SE_xx_*Test.java` + `selenium/base/` |
| **Kết quả & Report** | 97 lượt: 94 Pass / 3 Fail + Surefire Report | 24 lượt: 23 Pass / 1 Fail + TestNG HTML Report | 18 lượt: 17 Pass / 1 Fail + Extent Report + Screenshot |

## 3. Vị trí các file Report

Các file nằm trong `target/` (thư mục sinh ra khi chạy, đã được `.gitignore`; cần chạy lại lệnh tương ứng để tạo lại).

| Bộ test | File report | Nội dung |
| :--- | :--- | :--- |
| JUnit 5 | `target/surefire-reports/*.txt`, `TEST-com.demo.junit.*.xml` | Báo cáo Maven Surefire theo từng class (`TC_JU_xx`), liệt kê từng dòng dữ liệu và thông báo lỗi |
| TestNG | `target/surefire-reports/index.html`, `emailable-report.html`, `testng-results.xml` | TestNG HTML Report; thấy nhóm `smoke` / `regression` và method Fail |
| Selenium | `target/extent-reports/selenium-report.html` | Extent Report: 10 test class, ảnh chụp nhúng sẵn (base64) ở các bước quan trọng và khi kết thúc; ảnh khi Fail đi kèm thông báo lỗi |
| Selenium | `target/screenshots/*.png` | 43 ảnh: mỗi lượt chạy một ảnh `…_RESULT_PASS.png` / `…_RESULT_FAIL.png` và các ảnh theo bước (`…_buoc2_…`, `…_sau_khi_luu…`) |
| Selenium | `target/surefire-reports/TEST-com.demo.selenium.*.xml` | Kết quả Surefire cho UI test |

Mở report: mở trực tiếp file `.html` bằng trình duyệt (Extent Report đã nhúng sẵn ảnh nên mở được ngoài máy chạy).

## 4. Lưu ý khi chạy lại

* **Selenium không cần bật `AppServer`** — test tự chạy Tomcat nhúng trên cổng tự chọn trong cùng JVM (để reset được dữ liệu). Bỏ `-Dheadless=true` để xem trình duyệt chạy khi demo.
* `mvn test -Ptestng` dùng provider TestNG được khai báo trong profile `testng` của `pom.xml`; nếu thiếu, Surefire sẽ tự chọn JUnit Platform và bỏ qua `testng.xml`.
* Các lệnh trả về `BUILD FAILURE` là **đúng kỳ vọng** vì có test Fail do lỗi của code DEV (3 lỗi ở `bug-report.md`).
* Tích hợp CI (GitHub Actions) cần upload `target/surefire-reports/`, `target/extent-reports/` và `target/screenshots/` lên Artifacts (Yêu cầu Y5 của Assignment).
