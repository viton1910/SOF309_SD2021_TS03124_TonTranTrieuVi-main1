# BÁO CÁO LỖI (`bug-report.md`)

> Các lỗi dưới đây được phát hiện khi chạy bộ test (JUnit 5, TestNG, Selenium) so với đặc tả [`BUSINESS_RULES.md`](../BUSINESS_RULES.md). Theo nguyên tắc của đề, sinh viên **không sửa code DEV** trong `src/main/`; mục *Đề xuất sửa* chỉ là gợi ý cho nhóm DEV.
> Kết quả từng test case xem [`testcase.md`](testcase.md); số liệu tổng hợp và vị trí báo cáo xem [`test-report.md`](test-report.md).

## Tổng hợp

| Mã lỗi | Tiêu đề | Quy tắc vi phạm | Mức độ | Test case phát hiện | Trạng thái |
| :--- | :--- | :--- | :---: | :--- | :---: |
| BUG-01 | Ngưỡng coupon `SALE10`/`VIP50K` tính trên `subtotal` thay vì `afterBulk` | BR-DISC-03 | Cao | TC_JU_14 (dòng a, b, f) | Open |
| BUG-02 | `POST /products` không kiểm tra đăng nhập | BR-PROD-01 | Nghiêm trọng | TC_TN_05 (dòng b) | Open |
| BUG-03 | Form "Cập nhật sản phẩm" gửi sai tên trường `id`, sửa bị xử lý như thêm mới | BR-PROD-02 | Cao | TC_SE_09 | Open |

Các lỗi trên khớp với đúng 5 dòng/TC Fail trong lần chạy gần nhất; tất cả test case còn lại Pass.

---

## BUG-01 — Ngưỡng áp mã giảm giá tính sai căn cứ

| Mục | Nội dung |
| :--- | :--- |
| **Quy tắc vi phạm** | BR-DISC-03: *"Áp mã giảm giá (Coupon) — tính trên số tiền sau khi đã giảm theo số lượng (`afterBulk`)"*; `SALE10`/`VIP50K` chỉ giảm khi `afterBulk >= 500.000`. |
| **Vị trí code** | `src/main/java/com/demo/service/DiscountService.java` dòng 36 (`SALE10`) và dòng 40 (`VIP50K`): `if (subtotal >= MIN_ORDER_FOR_COUPON)`. |
| **Phát hiện bởi** | JUnit 5 — `TC_JU_14_CouponAfterBulkTest` (dòng a, b, f). |
| **Mức độ** | Cao — tính sai số tiền khách phải trả (khách được giảm giá không đủ điều kiện). |

**Các bước tái hiện**
1. Gọi `new DiscountService().calculateFinalPrice(unitPrice, quantity, coupon)` với các dữ liệu ở bảng dưới (hoặc chạy `mvn test -Pjunit`).

| Dòng | Input `(unitPrice, qty, coupon)` | `subtotal` | `afterBulk` | Kết quả mong đợi (theo BR) | Kết quả thực tế |
| :---: | :--- | ---: | ---: | ---: | ---: |
| (a) | `100000, 5, "SALE10"` | 500.000 | 475.000 | **475.000** (không giảm thêm) | 427.500 |
| (b) | `100000, 5, "VIP50K"` | 500.000 | 475.000 | **475.000** (không giảm thêm) | 425.000 |
| (f) | `105263, 5, "SALE10"` | 526.315 | 499.999,25 | **499.999,25** (không giảm thêm) | 449.999,325 |

**Nguyên nhân gốc:** điều kiện ngưỡng so sánh với `subtotal` (tổng tiền hàng trước giảm theo số lượng) trong khi BR yêu cầu `afterBulk`. Các dòng mà `subtotal` và `afterBulk` cùng nằm một phía của ngưỡng (c, d, e, g) vẫn đúng nên lỗi không lộ ra ở đó.

**Đề xuất sửa (cho DEV):** đổi hai điều kiện thành `if (afterBulk >= MIN_ORDER_FOR_COUPON)`.

---

## BUG-02 — `POST /products` không yêu cầu đăng nhập

| Mục | Nội dung |
| :--- | :--- |
| **Quy tắc vi phạm** | BR-PROD-01: *"Mọi thao tác trên `/products` (`GET`, `POST`) yêu cầu người dùng đã đăng nhập … Nếu chưa đăng nhập, chuyển hướng về `/login`."* |
| **Vị trí code** | `src/main/java/com/demo/servlet/ProductServlet.java` — `doPost` (dòng 49 trở đi) không gọi `isAuthenticated(req)`; chỉ `doGet` (dòng 29) có kiểm tra. |
| **Phát hiện bởi** | TestNG — `TC_TN_05_AuthGuardServletTestNG` (dòng b: `doPost` khi `getSession(false) == null`). |
| **Mức độ** | Nghiêm trọng — lỗ hổng phân quyền: người chưa đăng nhập vẫn thêm / sửa được sản phẩm bằng cách gửi trực tiếp request `POST`. |

**Các bước tái hiện**
1. Chạy `mvn test -Ptestng` (hoặc gọi `ProductServlet.doPost` với `session == null` và dữ liệu hợp lệ `code=SP005, name=Cap sac Anker 65W, price=650000, quantity=20, category=Phu kien`).

| | Nội dung |
| :--- | :--- |
| **Mong đợi** | `resp.sendRedirect("/login")`; không forward `products.jsp`; dữ liệu vẫn 4 sản phẩm, không có `SP005`. |
| **Thực tế** | Không redirect `/login`; servlet xử lý yêu cầu, thêm `SP005` và forward `products.jsp`. Mockito báo `resp.sendRedirect("/login")` *wanted but not invoked*. |

**Đối chiếu:** dòng (a) (`doGet`, không có session) và (c) (`doGet`, `currentUser == null`) Pass — `doGet` được bảo vệ đúng.

**Đề xuất sửa (cho DEV):** thêm vào đầu `doPost` đoạn kiểm tra giống `doGet`:
```java
if (!isAuthenticated(req)) {
    resp.sendRedirect(req.getContextPath() + "/login");
    return;
}
```

---

## BUG-03 — Form sửa sản phẩm gửi sai tên trường `id`

| Mục | Nội dung |
| :--- | :--- |
| **Quy tắc vi phạm** | BR-PROD-02: khi **cập nhật** thì *"cho phép giữ nguyên mã của chính mình"* (không được báo trùng mã với chính nó). |
| **Vị trí code** | `src/main/webapp/WEB-INF/views/products.jsp` dòng 40: `<input type="hidden" id="product-id" name="productId" …>`; `ProductServlet.java` dòng 51: `req.getParameter("id")`. Tên trường không khớp. |
| **Phát hiện bởi** | Selenium — `TC_SE_09_UpdateProductTest`. |
| **Mức độ** | Cao — chức năng **Cập nhật** sản phẩm không hoạt động trên giao diện. |

**Các bước tái hiện**
1. Đăng nhập `admin / Admin@123`, vào `/products`.
2. Bấm nút **Sửa** của `SP001` (`#btn-edit-1`) — form được điền sẵn dữ liệu.
3. Đổi tên thành `Ban phim co Keychron K2 V2`, giá `1950000`.
4. Bấm **Lưu sản phẩm** (`#btn-save`).

| | Nội dung |
| :--- | :--- |
| **Mong đợi** | Hiển thị `Cap nhat san pham thanh cong!`; dòng `SP001` có tên và giá mới; bảng vẫn 4 dòng. |
| **Thực tế** | Hiển thị lỗi `Ma san pham da ton tai: SP001`; không có thông báo thành công; dữ liệu không đổi. |

**Nguyên nhân gốc:** trình duyệt gửi tham số `productId`, servlet đọc `id` nên nhận `null` → rẽ nhánh **thêm mới** (`productService.create`) với mã `SP001` đã có → báo trùng mã.

**Vì sao TestNG không phát hiện:** `TC_TN_08` truyền thẳng tham số `id` vào request giả lập nên không đi qua form thật; lỗi chỉ lộ ra ở mức giao diện (E2E).

**Đề xuất sửa (cho DEV):** đổi `name="productId"` thành `name="id"` trong `products.jsp` (hoặc đọc `productId` ở servlet).

---

## Bằng chứng (sau khi chạy test)

| Lỗi | Bằng chứng |
| :--- | :--- |
| BUG-01 | `target/surefire-reports/TEST-com.demo.junit.discountservice.TC_JU_14_CouponAfterBulkTest.xml` (3 failure) |
| BUG-02 | `target/surefire-reports/index.html` / `emailable-report.html` (TestNG), method `chanKhiChuaDangNhap` dòng (b) |
| BUG-03 | `target/extent-reports/selenium-report.html` (có ảnh chụp) và `target/screenshots/TC_SE_09_*_RESULT_FAIL.png` |
