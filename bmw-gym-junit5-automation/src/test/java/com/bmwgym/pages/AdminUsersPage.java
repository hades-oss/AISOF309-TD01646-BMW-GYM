package com.bmwgym.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object Model cho trang Quan ly Tai khoan CRUD (admin-users.html) cua website BMW-GYM.
 */
public class AdminUsersPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Tabs & Search
    private final By staffTabBtn = By.cssSelector("button.dash-tab-btn[data-tab='tab-staff']");
    private final By auditTabBtn = By.cssSelector("button.dash-tab-btn[data-tab='tab-audit']");
    private final By tabTitle = By.id("users-tab-title");
    private final By searchInput = By.id("filter-user-search");
    private final By openCreateStaffBtn = By.id("btn-open-create-staff");

    // Modal Create Staff
    private final By modalCreateStaff = By.id("modal-create-staff");
    private final By staffFullNameInput = By.id("staff-input-fullname");
    private final By staffUsernameInput = By.id("staff-input-username");
    private final By staffEmailInput = By.id("staff-input-email");
    private final By staffPhoneInput = By.id("staff-input-phone");
    private final By staffPasswordInput = By.id("staff-input-password");
    private final By staffConfirmPwInput = By.id("staff-input-confirm-pw");
    private final By submitCreateStaffBtn = By.id("btn-submit-create-staff");

    // Modal View User
    private final By modalViewUser = By.id("modal-view-user");
    private final By viewUserUsername = By.id("view-user-username");
    private final By closeViewUserFooterBtn = By.id("btn-close-view-user-footer");

    // Modal Edit User
    private final By modalEditUser = By.id("modal-edit-user");
    private final By editFullNameInput = By.id("edit-input-fullname");
    private final By editAddressInput = By.id("edit-input-address");
    private final By submitEditUserBtn = By.id("btn-submit-edit-user");

    // Modal Confirm
    private final By modalConfirm = By.id("modal-confirm");
    private final By confirmAcceptBtn = By.id("btn-confirm-accept");

    // Toast & Audit
    private final By dangerToast = By.cssSelector(".toast-danger");
    private final By auditTableBody = By.id("audit-table-body");

    public AdminUsersPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/admin-users.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(tabTitle));
    }

    public void switchToStaffTab() {
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(staffTabBtn)));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(tabTitle, "Nhân Viên"));
    }

    public void switchToAuditTab() {
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(auditTabBtn)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(auditTableBody));
    }

    public void createStaff(String fullName, String username, String email, String phone, String password) {
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(openCreateStaffBtn)));
        WebElement modal = driver.findElement(modalCreateStaff);
        wait.until(ExpectedConditions.attributeContains(modal, "class", "active"));

        fillInput(wait.until(ExpectedConditions.visibilityOfElementLocated(staffFullNameInput)), fullName);
        fillInput(driver.findElement(staffUsernameInput), username);
        fillInput(driver.findElement(staffEmailInput), email);
        fillInput(driver.findElement(staffPhoneInput), phone);
        fillInput(driver.findElement(staffPasswordInput), password);
        fillInput(driver.findElement(staffConfirmPwInput), password);

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(submitCreateStaffBtn)));

        try {
            wait.until(ExpectedConditions.not(ExpectedConditions.attributeContains(modal, "class", "active")));
        } catch (TimeoutException e) {
            List<WebElement> messages = driver.findElements(By.cssSelector(".toast, .toast-danger, .field-error"));
            String info = messages.stream()
                    .map(WebElement::getText)
                    .filter(s -> s != null && !s.isBlank())
                    .collect(Collectors.joining(" | "));
            throw new TimeoutException("Modal tao Staff khong dong sau khi bam submit. Thong bao: [" + info + "]", e);
        }
    }

    public boolean isUserDisplayed(String username) {
        searchUser(username);
        return !driver.findElements(userRowByUsername(username)).isEmpty();
    }

    public String viewUserDetails(String username) {
        WebElement row = findUserRow(username);
        WebElement viewBtn = row.findElement(By.cssSelector("button[data-action='view']"));
        safeClick(viewBtn);

        WebElement modal = driver.findElement(modalViewUser);
        wait.until(ExpectedConditions.attributeContains(modal, "class", "active"));

        String usernameText = wait.until(ExpectedConditions.visibilityOfElementLocated(viewUserUsername)).getText().trim();

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(closeViewUserFooterBtn)));
        wait.until(ExpectedConditions.not(ExpectedConditions.attributeContains(modal, "class", "active")));
        return usernameText;
    }

    public void updateUserInfo(String username, String newFullName, String newAddress) {
        WebElement row = findUserRow(username);
        WebElement editBtn = row.findElement(By.cssSelector("button[data-action='edit']"));
        safeClick(editBtn);

        WebElement modal = driver.findElement(modalEditUser);
        wait.until(ExpectedConditions.attributeContains(modal, "class", "active"));

        fillInput(wait.until(ExpectedConditions.visibilityOfElementLocated(editFullNameInput)), newFullName);
        fillInput(driver.findElement(editAddressInput), newAddress);

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(submitEditUserBtn)));
        wait.until(ExpectedConditions.not(ExpectedConditions.attributeContains(modal, "class", "active")));
    }

    public void toggleLockUser(String username) {
        WebElement row = findUserRow(username);
        WebElement lockBtn = row.findElement(By.cssSelector("button[data-action='toggle-lock']"));
        safeClick(lockBtn);
        confirmModalIfOpened();
    }

    public void deleteUser(String username) {
        WebElement row = findUserRow(username);
        WebElement delBtn = row.findElement(By.cssSelector("button[data-action='safe-delete']"));
        safeClick(delBtn);
        confirmModalIfOpened();
    }

    public String getDangerToastText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(dangerToast)).getText().trim();
    }

    public String getAuditLogsText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(auditTableBody)).getText();
    }

    private WebElement findUserRow(String username) {
        searchUser(username);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(userRowByUsername(username)));
    }

    private void searchUser(String keyword) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        fillInput(search, keyword);
    }

    private void confirmModalIfOpened() {
        List<WebElement> modals = driver.findElements(modalConfirm);
        if (modals.isEmpty()) {
            return;
        }
        WebElement modal = modals.get(0);
        try {
            // Cho ngan (~800ms): neu nghiep vu chan bang toast-danger (VD BR-07 khoa admin duy nhat)
            // thi #modal-confirm se khong mo ra va ta bo qua de test doc .toast-danger.
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofMillis(800));
            shortWait.until(ExpectedConditions.attributeContains(modal, "class", "active"));

            WebElement acceptBtn = wait.until(ExpectedConditions.elementToBeClickable(confirmAcceptBtn));
            safeClick(acceptBtn);
            wait.until(ExpectedConditions.not(ExpectedConditions.attributeContains(modal, "class", "active")));
        } catch (TimeoutException ignored) {
            // He thong chan thao tac bang .toast-danger ma khong mo #modal-confirm
        }
    }

    private void fillInput(WebElement el, String value) {
        scrollToCenter(el);
        el.clear();
        if (value != null) {
            el.sendKeys(value);
        }
    }

    private void safeClick(WebElement el) {
        scrollToCenter(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }

    private By userRowByUsername(String username) {
        return By.xpath("//tbody[@id='users-table-body']/tr[.//span[@class='user-cell-handle' and normalize-space(.)='@" + username + "']]");
    }
}
