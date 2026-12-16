# HƯỚNG DẪN TÍCH HỢP & CHẠY KIỂM THỬ TỰ ĐỘNG — BMW GYM (Y4, Y5, Y6)

- **Sinh viên thực hiện:** Phạm Quốc Tú — MSSV: `TD01646`
- **Môn học:** Kiểm thử nâng cao cùng AI (`SOF309` / `AISOF309`)
- **Công nghệ:** Java 17, Maven, JUnit 5 (Jupiter 5.11.4), Selenium WebDriver 4.25.0, Page Object Model (POM), Extent Reports 5.1.2, Apache NetBeans IDE 28

## 1. Cấu trúc thư mục trên GitHub Repository (`hades-oss/AISOF309-TD01646-BMW-GYM`)

```text
<root-repo>/
├── .github/
│   └── workflows/
│       └── ci-automation-tests.yml          # Y5: GitHub Actions CI/CD (Smoke 7 TC / Full 25 TC + Upload Artifacts)
├── BMW-Completed-main/                      # Y1: Mã nguồn Web BMW GYM (shop.html, cart.html, checkout.html, login.html, register.html...)
├── bmw-gym-junit5-automation/               # Y4: Project Java 17 + Maven + JUnit 5 + Selenium 4 + Extent Reports
│   ├── pom.xml
│   ├── README_NetBeans_JUnit5.md
│   └── src/test/java/com/bmwgym/
│       ├── base/BaseTest.java
│       ├── pages/
│       │   ├── RegisterPage.java            # POM Đăng ký (register.html)
│       │   ├── LoginPage.java               # POM Đăng nhập (login.html)
│       │   ├── AdminUsersPage.java          # POM CRUD Tài khoản (admin-users.html)
│       │   ├── ShopPage.java                # POM Cửa hàng & Chi tiết sản phẩm (shop.html, product-detail.html)
│       │   ├── CartPage.java                # POM Giỏ hàng (cart.html)
│       │   └── CheckoutPage.java            # POM Đặt hàng, Thanh toán QR/COD & Lịch sử đơn (checkout.html, order-success.html, payment-qr.html, orders.html)
│       ├── tests/
│       │   ├── RegisterTest.java            # 5 Test Cases (BR-01, BR-03, BR-04)
│       │   ├── LoginTest.java               # 5 Test Cases (BR-05, BR-06)
│       │   ├── AdminUsersCrudTest.java      # 3 Test Cases (BR-05, BR-07, BR-09)
│       │   ├── CartTest.java                # 6 Test Cases (BR-13, BR-18)
│       │   └── CheckoutOrderTest.java       # 6 Test Cases (BR-03, BR-13, BR-18, BR-19)
│       └── utils/
│           ├── EmbeddedWebServer.java       # Tự động khởi chạy HTTP Server nội bộ cổng 8080 cho BMW-Completed-main
│           └── ExtentReportExtension.java   # JUnit 5 Extension xuất Extent Report HTML + ảnh Base64 khi lỗi
└── docs/
    ├── GD1_Y1_Y2_Y3/                        # Kế hoạch ASM, Test Plan, 48 Test Cases Controller + 25 UI Automation & Bug Report
    └── GD2_Y4_Y5_Y6/                        # Báo cáo Y4 (Selenium), Y5 (CI/CD), Y6 (Minh chứng AI)
```

## 2. Hướng dẫn chạy kiểm thử tại máy Local & Apache NetBeans IDE 28 (Y4)
**Yêu cầu môi trường:** JDK 17+ (hoặc JDK đi kèm Apache NetBeans IDE 28), Maven 3.8+, Google Chrome.
*(Không cần chạy Python HTTP server thủ công: lớp `EmbeddedWebServer.java` tự động phục vụ thư mục `../BMW-Completed-main` tại `http://127.0.0.1:8080`).*

### Cách 1: Chạy trực tiếp trên Apache NetBeans IDE 28
1. Mở **Apache NetBeans IDE 28** → **File → Open Project...** (`Ctrl+Shift+O`) → chọn thư mục `bmw-gym-junit5-automation`.
2. Nhấn **`Alt + F6`** (*Test Project*) để chạy toàn bộ **25 Test Cases**, hoặc mở từng file test (`CartTest.java`, `CheckoutOrderTest.java`, `LoginTest.java`, `RegisterTest.java`, `AdminUsersCrudTest.java`) và nhấn **`Ctrl + F6`** (*Test File*).

### Cách 2: Chạy bằng Maven CLI
Mở Terminal tại thư mục `bmw-gym-junit5-automation`:

* **Chạy toàn bộ 25 Test Cases (mở trình duyệt Chrome có giao diện):**
  ```bash
  mvn clean test
  ```
* **Chạy chế độ Headless (không mở cửa sổ trình duyệt, giống CI):**
  ```bash
  mvn clean test -Dheadless=true -DbaseUrl=http://127.0.0.1:8080 -DwebDir=../BMW-Completed-main
  ```
* **Chỉ chạy nhóm `smoke` (7 Test Cases cốt lõi trên cả 5 phân hệ):**
  ```bash
  mvn clean test -Dgroups=smoke -Dheadless=true -DbaseUrl=http://127.0.0.1:8080 -DwebDir=../BMW-Completed-main
  ```

### Xem báo cáo kết quả
* **Extent Report (HTML kèm ảnh chụp nếu lỗi):** `bmw-gym-junit5-automation/target/extent-reports/BMW_GYM_JUnit5_Automation_Report.html`
* **JUnit Surefire Report:** `bmw-gym-junit5-automation/target/surefire-reports/`

## 3. Hướng dẫn đẩy lên GitHub chạy CI/CD (Y5)
```bash
git add .
git commit -m "Add JUnit 5 + Selenium tests for Cart & Checkout (25/25 PASS) and sync ASM docs"
git push origin main
```
* **Push lên `main`/`master`:** Tự động chạy Full Regression Suite (**25 Test Cases**).
* **Tạo Pull Request** hoặc vào tab **Actions → Run workflow → chọn `smoke`:** Tự động chạy Smoke Suite (**7 Test Cases**).
* **Tải Artifacts báo cáo:** Vào kết quả chạy workflow → mục **Artifacts** để tải `bmw-gym-junit5-extent-report` và `bmw-gym-junit5-surefire-report`.
