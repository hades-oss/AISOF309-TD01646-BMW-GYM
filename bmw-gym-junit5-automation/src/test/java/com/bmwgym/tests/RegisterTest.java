package com.bmwgym.tests;

import com.bmwgym.base.BaseTest;
import com.bmwgym.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bo kiem thu tu dong trang Dang ky (register.html) tren website BMW-GYM.
 * Bao phu Business Rules: BR-01, BR-03, BR-04.
 */
@Tag("regression")
public class RegisterTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_REG_01 - Dang ky tai khoan Customer hop le va chuyen huong sang login.html")
    public void testRegisterValidCustomer() {
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);

        String uniqueUser = "bmwgym_" + (System.currentTimeMillis() % 100000);
        registerPage.fillRegistrationForm(
                "Pham Quoc Tu",
                uniqueUser,
                uniqueUser + "@bmwgym.vn",
                "VN",
                "0905123456",
                "BmwGym2026",
                "BmwGym2026",
                true
        );
        registerPage.submit();

        String successMsg = registerPage.getSuccessMessage();
        assertTrue(successMsg.contains("Tạo tài khoản thành công"),
                "Thong bao thanh cong khong khop: " + successMsg);
        wait.until(ExpectedConditions.urlContains("login.html"));
    }

    @Test
    @DisplayName("TC_REG_02 - Kiem tra bien username qua ngan 2 ky tu (BR-01 BVA)")
    public void testRegisterInvalidShortUsername() {
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);

        registerPage.fillRegistrationForm(
                "Nguyen Van A",
                "ab",
                "valid_user@bmwgym.vn",
                "VN",
                "0905123457",
                "BmwGym2026",
                "BmwGym2026",
                true
        );
        registerPage.submit();

        String err = registerPage.getUsernameError();
        assertTrue(err.contains("3") && err.contains("20"),
                "Phai bao loi do dai username 3-20 ky tu, thuc te: " + err);
    }

    @Test
    @DisplayName("TC_REG_03 - Kiem tra mat khau yeu 7 ky tu va xac nhan mat khau khong khop (BR-04 BVA)")
    public void testRegisterPasswordMismatchAndWeak() {
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);

        registerPage.fillRegistrationForm(
                "Nguyen Van B",
                "validuser03",
                "validuser03@bmwgym.vn",
                "VN",
                "0905123458",
                "Bmw2026",
                "Bmw2026Khac",
                true
        );
        registerPage.submit();

        String passErr = registerPage.getPasswordError();
        String confirmErr = registerPage.getConfirmPasswordError();
        assertTrue(!passErr.isEmpty(), "Phai hien thi loi mat khau toi thieu 8 ky tu");
        assertTrue(!confirmErr.isEmpty(), "Phai hien thi loi xac nhan mat khau khong khop");
    }

    @Test
    @DisplayName("TC_REG_04 - Kiem tra dinh dang SDT Viet Nam chua tien to +84 (BR-03)")
    public void testRegisterInvalidPhoneFormat() {
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);

        registerPage.fillRegistrationForm(
                "Nguyen Van C",
                "validuser04",
                "validuser04@bmwgym.vn",
                "VN",
                "+84905123459",
                "BmwGym2026",
                "BmwGym2026",
                true
        );
        registerPage.submit();

        String phoneErr = registerPage.getPhoneError();
        assertTrue(phoneErr.toLowerCase().contains("mã quốc gia") || !phoneErr.isEmpty(),
                "Phai chan SDT chua tien to +84, thuc te: " + phoneErr);
    }

    @Test
    @DisplayName("TC_REG_05 - Kiem tra dang ky trung username 'admin' da ton tai (BR-01)")
    public void testRegisterDuplicateUsername() {
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);

        registerPage.fillRegistrationForm(
                "Admin Clone",
                "admin",
                "admin_clone@bmwgym.vn",
                "VN",
                "0905123460",
                "BmwGym2026",
                "BmwGym2026",
                true
        );
        registerPage.submit();

        String userErr = registerPage.getUsernameError();
        assertTrue(userErr.contains("đã được sử dụng"),
                "Phai bao loi username da duoc su dung, thuc te: " + userErr);
    }
}
