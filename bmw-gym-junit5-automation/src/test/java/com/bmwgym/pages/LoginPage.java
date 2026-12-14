package com.bmwgym.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object Model cho trang Dang nhap (login.html) cua website BMW-GYM.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By identityInput = By.id("login-identity");
    private final By passwordInput = By.id("login-password");
    private final By rememberMeCheckbox = By.id("rememberMe");
    private final By loginButton = By.cssSelector("button.login-btn");

    private final By errorBanner = By.id("login-error-banner");
    private final By identityError = By.id("login-identity-error");
    private final By passwordError = By.id("login-password-error");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(identityInput));
    }

    public void login(String identity, String password) {
        WebElement idEl = wait.until(ExpectedConditions.visibilityOfElementLocated(identityInput));
        idEl.clear();
        if (identity != null) {
            idEl.sendKeys(identity);
        }

        WebElement passEl = driver.findElement(passwordInput);
        passEl.clear();
        if (password != null) {
            passEl.sendKeys(password);
        }

        driver.findElement(loginButton).click();
    }

    public void loginAsDefaultAdmin(String baseUrl) {
        open(baseUrl);
        login("admin", "Admin@2026");
        wait.until(ExpectedConditions.urlContains("admin-dashboard.html"));
    }

    public String getErrorBannerText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorBanner)).getText().trim();
    }

    public String getIdentityErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(identityError)).getText().trim();
    }

    public String getPasswordErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(passwordError)).getText().trim();
    }
}
