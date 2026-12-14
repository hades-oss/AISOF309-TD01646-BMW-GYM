# HƯỚNG DẪN TÍCH HỢP & CHẠY KIỂM THỬ TỰ ĐỘNG — BMW GYM (Y4, Y5, Y6)

## 1. Cấu trúc thư mục khi đưa lên GitHub Repository
Giải nén toàn bộ gói này vào **thư mục gốc (root)** của repository GitHub (ngang hàng với thư mục web `BMW-Completed-main`):

```text
<root-repo>/
├── .github/
│   └── workflows/
│       └── ci-automation-tests.yml       # Y5: GitHub Actions CI/CD (Smoke/Full + Upload Artifacts)
├── BMW-Completed-main/                   # Y1: Mã nguồn Web BMW GYM (login.html, register.html, admin-users.html...)
├── bmw-gym-automation/                   # Y4: Project Java 17 + Maven + Selenium 4 + TestNG + Extent Reports
│   ├── pom.xml
│   ├── testng.xml                        # Full Suite (13 Test Cases)
│   ├── testng-smoke.xml                  # Smoke Suite (4 Test Cases cốt lõi)
│   └── src/test/java/com/bmwgym/
│       ├── base/BaseTest.java
│       ├── pages/
│       │   ├── RegisterPage.java
│       │   ├── LoginPage.java
│       │   └── AdminUsersPage.java
│       ├── tests/
│       │   ├── RegisterTest.java         # 5 Test Cases (BR-01, BR-03, BR-04)
│       │   ├── LoginTest.java            # 5 Test Cases (Admin, Staff, Customer, Negative)
│       │   └── AdminUsersCrudTest.java   # 3 Test Cases (Full CRUD Staff, BR-05, BR-07, BR-09)
│       └── utils/ExtentReportListener.java
└── Y6_Minh_Chung_Su_Dung_AI_BMW_GYM.docx # Y6: Báo cáo minh chứng 5 giai đoạn ứng dụng AI
```

## 2. Hướng dẫn chạy kiểm thử tại máy Local (Y4)
**Yêu cầu môi trường:** JDK 17+, Maven 3.8+, Google Chrome và Python 3 (hoặc Live Server).

### Bước 1: Khởi chạy website BMW GYM tại cổng `8080`
Mở Terminal thứ nhất tại thư mục `BMW-Completed-main` và chạy:
```bash
python -m http.server 8080
```
*(Đảm bảo mở được `http://127.0.0.1:8080/login.html` trên trình duyệt).*

### Bước 2: Chạy Selenium Automation Test
Mở Terminal thứ hai tại thư mục `bmw-gym-automation`:

* **Chạy toàn bộ 13 Test Case (mở trình duyệt Chrome có giao diện):**
  ```bash
  mvn clean test -DbaseUrl=http://127.0.0.1:8080
  ```
* **Chạy riêng nhóm `smoke` (4 Test Case cốt lõi):**
  ```bash
  mvn clean test -DsuiteXmlFile=testng-smoke.xml -DbaseUrl=http://127.0.0.1:8080
  ```
* **Chạy chế độ Headless (không mở cửa sổ trình duyệt, giống CI):**
  ```bash
  mvn clean test -Dheadless=true -DbaseUrl=http://127.0.0.1:8080
  ```

### Bước 3: Xem báo cáo kết quả
* **Extent Report (HTML kèm ảnh chụp nếu lỗi):** `bmw-gym-automation/target/extent-reports/BMW_GYM_Automation_Report.html`
* **TestNG Surefire Report:** `bmw-gym-automation/target/surefire-reports/index.html`

## 3. Hướng dẫn đẩy lên GitHub chạy CI/CD (Y5)
```bash
git add .
git commit -m "Complete Y4 Selenium POM, Y5 GitHub Actions CI/CD, and Y6 AI Evidence"
git push origin main
```
* **Push lên `main`/`master`:** Tự động chạy Full Suite (`testng.xml`).
* **Tạo Pull Request** hoặc vào tab **Actions → Run workflow → chọn `smoke`:** Tự động chạy Smoke Suite (`testng-smoke.xml`).
* **Tải Artifacts báo cáo:** Vào kết quả chạy workflow → mục **Artifacts** để tải `bmw-gym-extent-report` và `bmw-gym-testng-surefire-report`.
