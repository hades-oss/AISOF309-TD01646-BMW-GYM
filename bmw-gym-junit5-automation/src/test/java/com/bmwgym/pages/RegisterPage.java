package com.bmwgym.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object Model cho trang Dang ky tai khoan (register.html) cua website BMW-GYM.
 */
public class RegisterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By fullNameInput = By.id("fullName");
    private final By usernameInput = By.id("username");
    private final By emailInput = By.id("email");
    private final By countryCodeSelect = By.id("country-code");
    private final By phoneInput = By.id("phone");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By termsCheckbox = By.id("terms");
    private final By registerButton = By.cssSelector("button.register-btn");

    private final By formSuccessAlert = By.id("form-success");
    private final By usernameError = By.id("username-error");
    private final By emailError = By.id("email-error");
    private final By phoneError = By.id("phone-error");
    private final By passwordError = By.id("password-error");
    private final By confirmPasswordError = By.id("confirmPassword-error");

    public RegisterPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
    }

    public void fillRegistrationForm(String fullName, String username, String email,
                                     String countryCode, String phone,
                                     String password, String confirmPassword, boolean acceptTerms) {
        typeText(fullNameInput, fullName);
        typeText(usernameInput, username);
        typeText(emailInput, email);

        if (countryCode != null && !countryCode.isEmpty()) {
            Select select = new Select(driver.findElement(countryCodeSelect));
            select.selectByValue(countryCode);
        }

        typeText(phoneInput, phone);
        typeText(passwordInput, password);
        typeText(confirmPasswordInput, confirmPassword);

        WebElement terms = driver.findElement(termsCheckbox);
        if (acceptTerms && !terms.isSelected()) {
            scrollToCenter(terms);
            try {
                terms.click();
            } catch (ElementClickInterceptedException e) {
                // Xu ly checkbox tuy chinh CSS (custom checkmark/label de len input#terms)
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", terms);
            }
        }
    }

    public void submit() {
        WebElement btn = driver.findElement(registerButton);
        scrollToCenter(btn);
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
    }

    public String getSuccessMessage() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(formSuccessAlert));
        return el.getText().trim();
    }

    public String getUsernameError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(usernameError)).getText().trim();
    }

    public String getEmailError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(emailError)).getText().trim();
    }

    public String getPhoneError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(phoneError)).getText().trim();
    }

    public String getPasswordError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(passwordError)).getText().trim();
    }

    public String getConfirmPasswordError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(confirmPasswordError)).getText().trim();
    }

    private void typeText(By locator, String value) {
        WebElement el = driver.findElement(locator);
        scrollToCenter(el);
        el.clear();
        if (value != null) {
            el.sendKeys(value);
        }
    }

    private void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }
}
