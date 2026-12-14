package com.bmwgym.tests;

import com.bmwgym.base.BaseTest;
import com.bmwgym.pages.LoginPage;
import com.bmwgym.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bo kiem thu tu dong trang Dang nhap (login.html) & phan quyen RBAC tren website BMW-GYM.
 * Bao phu Business Rules: BR-05, BR-06.
 */
@Tag("regression")
public class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOG_01 - Dang nhap tai khoan Admin mac dinh thanh cong (BR-06)")
    public void testLoginAdminSuccess() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "Admin@2026");

        wait.until(ExpectedConditions.urlContains("admin-dashboard.html"));
        assertTrue(driver.getCurrentUrl().contains("admin-dashboard.html"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOG_02 - Dang nhap tai khoan Staff mac dinh thanh cong (BR-06)")
    public void testLoginStaffSuccess() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("staff", "Staff@2026");

        wait.until(ExpectedConditions.urlContains("staff-dashboard.html"));
        assertTrue(driver.getCurrentUrl().contains("staff-dashboard.html"));
    }

    @Test
    @DisplayName("TC_LOG_03 - Dang ky Customer moi va dang nhap chuyen ve trang chu index.html (BR-06)")
    public void testLoginNewlyRegisteredCustomer() {
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);

        String newUser = "cust_" + (System.currentTimeMillis() % 100000);
        registerPage.fillRegistrationForm(
                "Khach Hang Moi",
                newUser,
                newUser + "@bmwgym.vn",
                "VN",
                "0912345678",
                "BmwGym2026",
                "BmwGym2026",
                true
        );
        registerPage.submit();
        wait.until(ExpectedConditions.urlContains("login.html"));

        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.login(newUser, "BmwGym2026");

        wait.until(ExpectedConditions.urlContains("index.html"));
        assertTrue(driver.getCurrentUrl().contains("index.html"));
    }

    @Test
    @DisplayName("TC_LOG_04 - Dang nhap sai mat khau hien thi thong bao loi")
    public void testLoginWrongPassword() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "SaiMatKhau123");

        String passErr = loginPage.getPasswordErrorText();
        assertTrue(passErr.contains("Mật khẩu không chính xác"),
                "Thong bao loi sai mat khau khong khop: " + passErr);
    }

    @Test
    @DisplayName("TC_LOG_05 - Bo trong ca 2 o dang nhap hien thi loi bat buoc nhap")
    public void testLoginEmptyFields() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("", "");

        String idErr = loginPage.getIdentityErrorText();
        String passErr = loginPage.getPasswordErrorText();
        assertTrue(!idErr.isEmpty(), "Phai bao loi bat buoc nhap tai khoan");
        assertTrue(!passErr.isEmpty(), "Phai bao loi bat buoc nhap mat khau");
    }
}
