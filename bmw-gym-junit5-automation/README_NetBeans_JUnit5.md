# HƯỚNG DẪN TÍCH HỢP & CHẠY JUNIT 5 + SELENIUM 4 TRÊN APACHE NETBEANS (BMW GYM)

## 1. Cấu trúc thư mục tích hợp chuẩn
Giải nén thư mục `bmw-gym-junit5-automation` đặt **ngang hàng** với thư mục source website `BMW-Completed-main`:

```text
<Thu_Muc_Goc>/
├── BMW-Completed-main/            <-- Source code website BMW-GYM (index.html, login.html, register.html...)
└── bmw-gym-junit5-automation/     <-- Project Maven JUnit 5 + Selenium WebDriver 4
    ├── pom.xml
    └── src/test/java/com/bmwgym/
        ├── base/BaseTest.java
        ├── pages/
        │   ├── RegisterPage.java
        │   ├── LoginPage.java
        │   └── AdminUsersPage.java
        ├── tests/
        │   ├── RegisterTest.java
        │   ├── LoginTest.java
        │   └── AdminUsersCrudTest.java
        └── utils/
            ├── EmbeddedWebServer.java
            └── ExtentReportExtension.java
```

## 2. Cách mở và chạy trực tiếp bằng Apache NetBeans
1. Mở **Apache NetBeans IDE** -> chọn **File -> Open Project...** (`Ctrl+Shift+O`).
2. Trỏ tới thư mục `bmw-gym-junit5-automation` (có biểu tượng Maven `ma`) -> bấm **Open Project**.
3. Chuột phải vào project `BMW GYM - Selenium 4 + JUnit 5 Automation` -> chọn **Clean and Build**.
4. Chuột phải vào project -> chọn **Test** (hoặc nhấn phím tắt **`Alt + F6`**).
5. Xem báo cáo kết quả:
   - Tab **Test Results** ngay trong NetBeans.
   - File HTML: `bmw-gym-junit5-automation/target/extent-reports/BMW_GYM_JUnit5_Automation_Report.html`.
