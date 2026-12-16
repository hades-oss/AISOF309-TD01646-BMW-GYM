# BMW GYM — Website & Selenium 4 + JUnit 5 Automation CI/CD

Kho lưu trữ mã nguồn website **BMW GYM**, bộ kiểm thử tự động **Selenium WebDriver 4 + JUnit 5 (Java 17, Maven)**, cấu hình **GitHub Actions CI/CD** và toàn bộ hồ sơ báo cáo kiểm thử (Giai đoạn 1 & Giai đoạn 2).

## Cấu trúc thư mục

```text
.
├── .github/workflows/ci-automation-tests.yml   # GitHub Actions CI/CD (Smoke / Full Headless)
├── BMW-Completed-main/                         # Mã nguồn Website BMW GYM
├── bmw-gym-junit5-automation/                  # Dự án kiểm thử tự động JUnit 5 + Selenium 4 (Maven / NetBeans 28)
│   ├── pom.xml
│   └── src/test/java/com/bmwgym/
│       ├── base/BaseTest.java
│       ├── pages/{AdminUsersPage,CartPage,CheckoutPage,LoginPage,RegisterPage,ShopPage}.java
│       ├── tests/{AdminUsersCrudTest,CartTest,CheckoutOrderTest,LoginTest,RegisterTest}.java
│       └── utils/{EmbeddedWebServer,ExtentReportExtension}.java
└── docs/
    ├── GD1_Y1_Y2_Y3/                           # Hồ sơ & Test Case Giai đoạn 1 (Y1-Y3)
    └── GD2_Y4_Y5_Y6/                           # Báo cáo Selenium, CI/CD & AI Giai đoạn 2 (Y4-Y6)
```

## Phạm vi kiểm thử tự động (25 Test Cases — 100% PASS)

- **Đăng ký (`RegisterTest`):** 5 test cases (`TC_REG_01`–`TC_REG_05`, 1 smoke)
- **Đăng nhập (`LoginTest`):** 5 test cases (`TC_LOG_01`–`TC_LOG_05`, 2 smoke)
- **Quản trị CRUD Tài khoản (`AdminUsersCrudTest`):** 3 test cases (`TC_CRUD_01`–`TC_CRUD_03`, 1 smoke)
- **Giỏ hàng (`CartTest`):** 6 test cases (`TC_CART_01`–`TC_CART_06`, 1 smoke)
- **Đặt hàng & Thanh toán (`CheckoutOrderTest`):** 6 test cases (`TC_ORD_01`–`TC_ORD_06`, 2 smoke)

## Chạy kiểm thử tự động cục bộ

```bash
cd bmw-gym-junit5-automation

# Chạy toàn bộ 25 test cases (có giao diện trình duyệt)
mvn clean test

# Chạy chế độ Headless (giống GitHub Actions CI)
mvn clean test -Dheadless=true -DbaseUrl=http://127.0.0.1:8080 -DwebDir=../BMW-Completed-main

# Chỉ chạy nhóm Smoke Test (7 test cases cốt lõi)
mvn clean test -Dgroups=smoke -Dheadless=true -DbaseUrl=http://127.0.0.1:8080 -DwebDir=../BMW-Completed-main
```

Sau khi chạy xong, báo cáo chi tiết được xuất tự động tại:
- Extent Report HTML: `bmw-gym-junit5-automation/target/extent-reports/BMW_GYM_JUnit5_Automation_Report.html`
- JUnit Surefire Report: `bmw-gym-junit5-automation/target/surefire-reports/`
