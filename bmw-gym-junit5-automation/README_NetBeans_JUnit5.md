# HƯỚNG DẪN TÍCH HỢP & CHẠY JUNIT 5 + SELENIUM 4 TRÊN APACHE NETBEANS IDE 28 (BMW GYM)

## 1. Cấu trúc thư mục tích hợp chuẩn
Đặt thư mục `bmw-gym-junit5-automation` **ngang hàng** với thư mục source website `BMW-Completed-main`:

```text
<Thu_Muc_Goc>/
├── BMW-Completed-main/            <-- Source code website BMW-GYM (index.html, shop.html, cart.html, checkout.html, login.html, register.html...)
└── bmw-gym-junit5-automation/     <-- Project Maven JUnit 5 + Selenium WebDriver 4 (25 Test Cases)
    ├── pom.xml
    └── src/test/java/com/bmwgym/
        ├── base/BaseTest.java
        ├── pages/
        │   ├── RegisterPage.java
        │   ├── LoginPage.java
        │   ├── AdminUsersPage.java
        │   ├── ShopPage.java
        │   ├── CartPage.java
        │   └── CheckoutPage.java
        ├── tests/
        │   ├── RegisterTest.java          # 5 Test Cases (Đăng ký)
        │   ├── LoginTest.java             # 5 Test Cases (Đăng nhập)
        │   ├── AdminUsersCrudTest.java    # 3 Test Cases (CRUD Tài khoản)
        │   ├── CartTest.java              # 6 Test Cases (Giỏ hàng)
        │   └── CheckoutOrderTest.java     # 6 Test Cases (Đặt hàng & Thanh toán)
        └── utils/
            ├── EmbeddedWebServer.java
            └── ExtentReportExtension.java
```

## 2. Cách mở và chạy trực tiếp bằng Apache NetBeans IDE 28
1. Mở **Apache NetBeans IDE 28** -> chọn **File -> Open Project...** (`Ctrl+Shift+O`).
2. Trỏ tới thư mục `bmw-gym-junit5-automation` (biểu tượng Maven `ma`) -> bấm **Open Project**.
3. Chuột phải vào project `BMW GYM - Selenium 4 + JUnit 5 Automation` -> chọn **Clean and Build**.
4. Chạy kiểm thử:
   - Chạy toàn bộ 25 test cases: Chuột phải project -> **Test** (hoặc nhấn **`Alt + F6`**).
   - Chạy riêng từng chức năng (`CartTest`, `CheckoutOrderTest`, `LoginTest`, `RegisterTest`, `AdminUsersCrudTest`): mở file test -> nhấn **`Ctrl + F6`** (*Test File*).
5. Xem báo cáo kết quả:
   - Tab **Test Results** ngay trong Apache NetBeans IDE 28 (hiển thị xanh 25/25 Passed).
   - File HTML: `bmw-gym-junit5-automation/target/extent-reports/BMW_GYM_JUnit5_Automation_Report.html`.
