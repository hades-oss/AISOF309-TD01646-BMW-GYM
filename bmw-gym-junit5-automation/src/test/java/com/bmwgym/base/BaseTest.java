package com.bmwgym.base;

import com.bmwgym.utils.EmbeddedWebServer;
import com.bmwgym.utils.ExtentReportExtension;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Lop co so cho toan bo kiem thu tu dong Selenium 4 + JUnit 5 tren website BMW-GYM.
 */
@ExtendWith(ExtentReportExtension.class)
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static String baseUrl;

    @BeforeAll
    public static void startWebsiteServer() {
        String configuredUrl = System.getProperty("baseUrl");
        baseUrl = (configuredUrl != null && !configuredUrl.isBlank())
                ? configuredUrl.replaceAll("/+$", "")
                : "http://127.0.0.1:8080";

        String configuredWebDir = System.getProperty("webDir");
        EmbeddedWebServer.ensureStarted(baseUrl, configuredWebDir);
    }

    @AfterAll
    public static void stopWebsiteServer() {
        EmbeddedWebServer.stopIfStartedByUs();
    }

    @BeforeEach
    public void setUpBrowser() {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        options.addArguments("--remote-allow-origins=*");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Co lap du lieu: mo trang chu va xoa sach localStorage/sessionStorage truoc moi Test Case
        clearBrowserStorage();
    }

    protected void clearBrowserStorage() {
        driver.get(baseUrl + "/index.html");
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
    }

    /**
     * Dang xuat phien dang nhap hien tai ma KHONG xoa danh sach tai khoan (bmw_users) trong localStorage.
     */
    protected void logoutCurrentSession() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(
                "window.sessionStorage.removeItem('bmw_current_user');" +
                "window.localStorage.removeItem('bmw_current_user');" +
                "window.sessionStorage.removeItem('bmw_return_url');" +
                "if (window.BMW_AUTH_GUARD && typeof window.BMW_AUTH_GUARD.logout === 'function') {" +
                "    window.BMW_AUTH_GUARD.logout();" +
                "}"
        );
    }

    public WebDriver getDriver() {
        return driver;
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
