package com.bmwgym.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;

/**
 * Page Object Model cho luong Dat hang & Thanh toan (checkout.html, order-success.html,
 * payment-qr.html va orders.html) cua website BMW-GYM.
 */
public class CheckoutPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Checkout form & empty state (checkout.html)
    private final By checkoutForm = By.id("checkout-form");
    private final By emptyCartState = By.cssSelector("#checkout-page-container .checkout-empty-state");
    private final By emptyStateHeading = By.cssSelector("#checkout-page-container .checkout-empty-state h2");
    private final By emptyStateShopLink = By.cssSelector("#checkout-page-container .checkout-empty-state a[href='shop.html']");

    private final By fullNameInput = By.id("checkout-fullname");
    private final By phoneCodeSelect = By.id("checkout-phone-code");
    private final By phoneInput = By.id("checkout-phone");
    private final By addressInput = By.id("checkout-address");
    private final By notesInput = By.id("checkout-notes");

    private final By fullNameError = By.id("error-fullname");
    private final By phoneError = By.id("error-phone");
    private final By addressError = By.id("error-address");

    private final By qrRadioInput = By.cssSelector("input.pm-radio[value='QR']");
    private final By codRadioInput = By.cssSelector("input.pm-radio[value='COD']");
    private final By qrPreviewBox = By.id("checkout-qr-box");
    private final By codPreviewBox = By.id("checkout-cod-box");

    private final By shippingFeeValue = By.xpath(
            "//div[@class='checkout-totals-row'][span[contains(.,'Phí vận chuyển')]]/span[2]");
    private final By finalAmount = By.id("checkout-final-amount");
    private final By submitOrderBtn = By.id("btn-submit-order");

    // Order success page (order-success.html)
    private final By orderSuccessHeading = By.cssSelector("#order-success-container .success-screen-box h2");
    private final By orderSuccessMeta = By.cssSelector("#order-success-container .success-order-meta");

    // Payment QR page (payment-qr.html)
    private final By qrAmountText = By.cssSelector("#payment-qr-container .qr-amount-box strong");
    private final By qrStatusBadge = By.id("qr-payment-status-badge");
    private final By confirmPaidBtn = By.id("btn-confirm-paid");
    private final By qrSuccessHeading = By.cssSelector("#payment-qr-container .success-screen-box h2");
    private final By qrSuccessMeta = By.cssSelector("#payment-qr-container .success-order-meta");

    // Orders history page (orders.html)
    private final By ordersContainerChild = By.cssSelector("#orders-page-container .orders-list, #orders-page-container .checkout-empty-state");

    public CheckoutPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/checkout.html");
        waitUntilCheckoutRendered();
    }

    public void waitUntilCheckoutRendered() {
        wait.until(d -> !d.findElements(checkoutForm).isEmpty() || !d.findElements(emptyCartState).isEmpty());
    }

    public boolean isEmptyCartStateDisplayed() {
        waitUntilCheckoutRendered();
        return !driver.findElements(emptyCartState).isEmpty()
                && driver.findElement(emptyCartState).isDisplayed();
    }

    public boolean isCheckoutFormDisplayed() {
        waitUntilCheckoutRendered();
        return !driver.findElements(checkoutForm).isEmpty()
                && driver.findElement(checkoutForm).isDisplayed();
    }

    public String getEmptyStateHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(emptyStateHeading)).getText().trim();
    }

    public boolean hasContinueShoppingLink() {
        return !driver.findElements(emptyStateShopLink).isEmpty();
    }

    public void fillShippingInfo(String fullName, String phone, String address, String notes) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(fullNameInput));
        typeText(fullNameInput, fullName);
        typeText(phoneInput, phone);
        typeText(addressInput, address);
        if (notes != null) {
            typeText(notesInput, notes);
        }
    }

    public void fillAddress(String address) {
        typeText(addressInput, address);
    }

    public String getFullNameValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(fullNameInput)).getAttribute("value");
    }

    public String getPhoneValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(phoneInput)).getAttribute("value");
    }

    public String getSelectedPhoneDialCode() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(phoneCodeSelect)).getAttribute("value");
    }

    public void selectPaymentMethodCod() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(codRadioInput));
        safeClick(radio);
        wait.until(ExpectedConditions.visibilityOfElementLocated(codPreviewBox));
    }

    public void selectPaymentMethodQr() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(qrRadioInput));
        if (!radio.isSelected()) {
            safeClick(radio);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(qrPreviewBox));
    }

    public String getShippingFeeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(shippingFeeValue)).getText().trim();
    }

    public String getFinalTotalText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(finalAmount)).getText().trim();
    }

    public void submitOrder() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(submitOrderBtn));
        safeClick(btn);
    }

    public String getFullNameError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(fullNameError)).getText().trim();
    }

    public String getPhoneError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(phoneError)).getText().trim();
    }

    public String getAddressError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(addressError)).getText().trim();
    }

    public void waitForOrderSuccessPage() {
        wait.until(ExpectedConditions.urlContains("order-success.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(orderSuccessHeading));
    }

    public String getOrderSuccessHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(orderSuccessHeading)).getText().trim();
    }

    public String getOrderSuccessMetaText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(orderSuccessMeta)).getText();
    }

    public void waitForPaymentQrPage() {
        wait.until(ExpectedConditions.urlContains("payment-qr.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmPaidBtn));
    }

    public String getQrAmountText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(qrAmountText)).getText().trim();
    }

    public String getQrStatusBadgeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(qrStatusBadge)).getText().trim();
    }

    public void confirmSimulatedQrPayment() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(confirmPaidBtn));
        safeClick(btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(qrSuccessHeading));
    }

    public String getQrSuccessHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(qrSuccessHeading)).getText().trim();
    }

    public String getQrSuccessMetaText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(qrSuccessMeta)).getText();
    }

    public String getOrderIdFromCurrentUrl() {
        String url = driver.getCurrentUrl();
        String query = URI.create(url).getQuery();
        if (query != null) {
            for (String pair : query.split("&")) {
                String[] kv = pair.split("=");
                if (kv.length == 2 && "orderId".equals(kv[0])) {
                    return kv[1];
                }
            }
        }
        return "";
    }

    public void openOrdersHistory(String baseUrl) {
        driver.get(baseUrl + "/orders.html");
        wait.until(ExpectedConditions.presenceOfElementLocated(ordersContainerChild));
    }

    public boolean isOrderDisplayedInHistory(String orderId) {
        return !driver.findElements(By.cssSelector(".order-card[data-order-id='" + orderId + "']")).isEmpty();
    }

    public String getOrderCardText(String orderId) {
        WebElement card = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".order-card[data-order-id='" + orderId + "']")));
        return card.getText();
    }

    private void typeText(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollToCenter(el);
        el.clear();
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private void safeClick(WebElement element) {
        scrollToCenter(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }
}
