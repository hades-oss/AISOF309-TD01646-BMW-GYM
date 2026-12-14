package com.bmwgym.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.bmwgym.base.BaseTest;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * JUnit 5 Extension tu dong xuat bao cao Extent Reports HTML kem anh chup Base64 khi test loi.
 */
public class ExtentReportExtension implements BeforeAllCallback, BeforeEachCallback, AfterAllCallback, TestWatcher {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        if (extent == null) {
            Path reportDir = Paths.get("target", "extent-reports");
            Files.createDirectories(reportDir);
            String reportPath = reportDir.resolve("BMW_GYM_JUnit5_Automation_Report.html").toString();

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle("BMW GYM - JUnit 5 & Selenium Report");
            spark.config().setReportName("Bao Cao Kiem Thu Tu Dong Website BMW GYM (JUnit 5)");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Du an", "BMW GYM Web Application");
            extent.setSystemInfo("Framework", "JUnit 5 (Jupiter) + Selenium WebDriver 4");
            extent.setSystemInfo("IDE", "Apache NetBeans / Maven");
        }
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        String className = context.getTestClass().map(Class::getSimpleName).orElse("UnknownClass");
        String displayName = context.getDisplayName();
        ExtentTest test = extent.createTest(className + " :: " + displayName);
        context.getTags().forEach(test::assignCategory);
        CURRENT_TEST.set(test);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.PASS, "Test case dat yeu cau (PASS): " + context.getDisplayName());
        }
        cleanupDriver(context);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.FAIL, "Test case that bai (FAIL): " + cause.getMessage());
            WebDriver driver = extractDriver(context);
            if (driver != null) {
                try {
                    String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                    test.fail("Anh chup man hinh tai thoi diem loi:",
                            MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                } catch (Exception ignored) {
                }
            }
        }
        cleanupDriver(context);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.SKIP, "Test bi bo qua: " + (cause != null ? cause.getMessage() : ""));
        }
        cleanupDriver(context);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        String className = context.getTestClass().map(Class::getSimpleName).orElse("UnknownClass");
        ExtentTest test = extent.createTest(className + " :: " + context.getDisplayName());
        test.log(Status.SKIP, "Test bi vo hieu hoa: " + reason.orElse(""));
    }

    @Override
    public void afterAll(ExtensionContext context) {
        if (extent != null) {
            extent.flush();
        }
    }

    private WebDriver extractDriver(ExtensionContext context) {
        return context.getTestInstance()
                .filter(BaseTest.class::isInstance)
                .map(BaseTest.class::cast)
                .map(BaseTest::getDriver)
                .orElse(null);
    }

    private void cleanupDriver(ExtensionContext context) {
        context.getTestInstance()
                .filter(BaseTest.class::isInstance)
                .map(BaseTest.class::cast)
                .ifPresent(BaseTest::quitDriver);
        CURRENT_TEST.remove();
    }
}
