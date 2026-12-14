package com.bmwgym.tests;

import com.bmwgym.base.BaseTest;
import com.bmwgym.pages.AdminUsersPage;
import com.bmwgym.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bo kiem thu tu dong CRUD Quan ly Tai khoan (admin-users.html) tren website BMW-GYM.
 * Bao phu Business Rules: BR-05, BR-07, BR-09.
 */
@Tag("regression")
public class AdminUsersCrudTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_CRUD_01 - Luong E2E CRUD tai khoan Staff (Create -> Read -> Update -> Lock/Unlock -> Delete -> Audit Log)")
    public void testFullStaffAccountCrudLifecycle() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.loginAsDefaultAdmin(baseUrl);

        AdminUsersPage usersPage = new AdminUsersPage(driver, wait);
        usersPage.open(baseUrl);
        usersPage.switchToStaffTab();

        String staffUser = "staff_" + (System.currentTimeMillis() % 100000);
        // 1. Create Staff
        usersPage.createStaff(
                "Nhan Vien Test",
                staffUser,
                staffUser + "@bmwgym.vn",
                "0905999888",
                "Staff@2026"
        );
        assertTrue(usersPage.isUserDisplayed(staffUser), "Tai khoan Staff moi phai hien thi trong bang");

        // 2. Read / View Detail
        String detailText = usersPage.viewUserDetails(staffUser);
        assertTrue(detailText.contains(staffUser), "Modal xem chi tiet phai chua username Staff");

        // 3. Update Info
        usersPage.updateUserInfo(staffUser, "Nhan Vien Da Cap Nhat", "Da Nang");
        assertTrue(usersPage.isUserDisplayed(staffUser), "Tai khoan Staff van hien thi sau khi cap nhat");

        // 4. Lock & Unlock
        usersPage.toggleLockUser(staffUser);
        usersPage.toggleLockUser(staffUser);

        // 5. Delete
        usersPage.deleteUser(staffUser);
        assertFalse(usersPage.isUserDisplayed(staffUser), "Tai khoan Staff phai bien mat sau khi xoa");

        // 6. Verify Audit Log (BR-09)
        usersPage.switchToAuditTab();
        String auditText = usersPage.getAuditLogsText();
        assertTrue(auditText.contains(staffUser), "Nhat ky Audit Log phai ghi lai thao tac voi " + staffUser);
    }

    @Test
    @DisplayName("TC_CRUD_02 - Bao ve tai khoan Admin chinh thuc duy nhat khoi thao tac khoa (BR-07)")
    public void testLastActiveAdminProtection() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.loginAsDefaultAdmin(baseUrl);

        AdminUsersPage usersPage = new AdminUsersPage(driver, wait);
        usersPage.open(baseUrl);
        usersPage.switchToStaffTab();

        // Thu khoa tai khoan 'admin' duy nhat
        usersPage.toggleLockUser("admin");
        String toastMsg = usersPage.getDangerToastText();
        assertTrue(!toastMsg.isEmpty(), "Phai hien thi thong bao do (.toast-danger) chan khoa Admin duy nhat");
    }

    @Test
    @DisplayName("TC_CRUD_03 - Tai khoan bi khoa (locked) khong the dang nhap lai he thong (BR-05)")
    public void testLockedAccountCannotLogin() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.loginAsDefaultAdmin(baseUrl);

        AdminUsersPage usersPage = new AdminUsersPage(driver, wait);
        usersPage.open(baseUrl);
        usersPage.switchToStaffTab();

        String lockedStaff = "lock_" + (System.currentTimeMillis() % 100000);
        usersPage.createStaff(
                "Staff Bi Khoa",
                lockedStaff,
                lockedStaff + "@bmwgym.vn",
                "0905777666",
                "Staff@2026"
        );
        usersPage.toggleLockUser(lockedStaff);

        // Dang xuat phien hien tai (giu nguyen bmw_users trong localStorage) va thu dang nhap bang tai khoan da bi khoa
        logoutCurrentSession();
        loginPage.open(baseUrl);
        loginPage.login(lockedStaff, "Staff@2026");

        String bannerText = loginPage.getErrorBannerText();
        assertTrue(!bannerText.isEmpty() && bannerText.toLowerCase().contains("khóa"),
                "Tai khoan bi khoa phai bi chan dang nhap kem banner loi chua thong bao bi khoa, thuc te: " + bannerText);
    }
}
