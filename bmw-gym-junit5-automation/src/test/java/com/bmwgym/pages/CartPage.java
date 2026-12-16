package com.bmwgym.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object Model cho trang Gio hang (cart.html) cua website BMW-GYM.
 * Khop 100% voi logic render trong js/cart.js.
 */
public class CartPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cartWrapper = By.cssSelector("#cart-page-content .cart-wrapper");
    private final By cartEmptyView = By.cssSelector("#cart-page-content .cart-empty-view");
    private final By cartEmptyHeading = By.cssSelector("#cart-page-content .cart-empty-view h2");
    private final By cartItems = By.cssSelector("#cart-page-content .cart-item");
    private final By clearCartBtn = By.id("cart-clear-btn");
    private final By proceedCheckoutBtn = By.cssSelector("button.checkout-btn");
    private final By headerBagBadge = By.cssSelector(".bag i");

    private final By summaryTotalQty = By.xpath(
            "//div[@class='cart-summary-box']//div[@class='summary-line'][span[contains(.,'TỔNG SỐ LƯỢNG')]]/strong");
    private final By summarySubtotal = By.xpath(
            "//div[@class='cart-summary-box']//div[@class='summary-line'][span[contains(.,'TẠM TÍNH')]]/span[2]");
    private final By summaryShipping = By.xpath(
            "//div[@class='cart-summary-box']//div[@class='summary-line'][span[contains(.,'VẬN CHUYỂN')]]/span[2]");
    private final By summaryTotal = By.cssSelector(".cart-summary-box .summary-total strong");

    private final By warningToastMsg = By.cssSelector("#bmw-cart-toast.show.warning .toast-msg");
    private final By infoToastMsg = By.cssSelector("#bmw-cart-toast.show .toast-msg");

    public CartPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/cart.html");
        waitUntilCartRendered();
    }

    public void reload() {
        driver.navigate().refresh();
        waitUntilCartRendered();
    }

    public void waitUntilCartRendered() {
        wait.until(d -> !d.findElements(cartWrapper).isEmpty() || !d.findElements(cartEmptyView).isEmpty());
    }

    public boolean isCartEmpty() {
        waitUntilCartRendered();
        return !driver.findElements(cartEmptyView).isEmpty()
                && driver.findElement(cartEmptyView).isDisplayed();
    }

    public String getEmptyCartHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(cartEmptyHeading)).getText().trim();
    }

    public int getCartItemCount() {
        waitUntilCartRendered();
        return driver.findElements(cartItems).size();
    }

    public boolean isProductInCart(String productId) {
        waitUntilCartRendered();
        return !driver.findElements(cartItemById(productId)).isEmpty();
    }

    public int getProductQuantity(String productId) {
        WebElement qtyEl = wait.until(ExpectedConditions.visibilityOfElementLocated(qtyNumberById(productId)));
        return Integer.parseInt(qtyEl.getText().trim());
    }

    public String getProductLineTotalText(String productId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lineTotalById(productId))).getText().trim();
    }

    public void increaseQuantity(String productId) {
        int before = getProductQuantity(productId);
        WebElement plusBtn = wait.until(ExpectedConditions.elementToBeClickable(plusBtnById(productId)));
        safeClick(plusBtn);
        wait.until(d -> getProductQuantity(productId) == before + 1);
    }

    public String increaseQuantityExpectingStockWarning(String productId) {
        WebElement plusBtn = wait.until(ExpectedConditions.elementToBeClickable(plusBtnById(productId)));
        safeClick(plusBtn);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(warningToastMsg)).getText().trim();
    }

    public void decreaseQuantity(String productId) {
        int before = getProductQuantity(productId);
        WebElement minusBtn = wait.until(ExpectedConditions.elementToBeClickable(minusBtnById(productId)));
        safeClick(minusBtn);
        if (before > 1) {
            wait.until(d -> getProductQuantity(productId) == before - 1);
        } else {
            wait.until(ExpectedConditions.visibilityOfElementLocated(qtyNumberById(productId)));
        }
    }

    public void removeProduct(String productId) {
        WebElement removeBtn = wait.until(ExpectedConditions.elementToBeClickable(removeBtnById(productId)));
        safeClick(removeBtn);
        wait.until(d -> d.findElements(cartItemById(productId)).isEmpty());
    }

    public void clearCartAndConfirm() {
        WebElement clearBtn = wait.until(ExpectedConditions.elementToBeClickable(clearCartBtn));
        safeClick(clearBtn);
        Alert confirmDialog = wait.until(ExpectedConditions.alertIsPresent());
        confirmDialog.accept();
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartEmptyView));
    }

    public int getSummaryTotalQuantity() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(summaryTotalQty)).getText().trim();
        return Integer.parseInt(text);
    }

    public String getSummarySubtotalText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(summarySubtotal)).getText().trim();
    }

    public String getSummaryShippingText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(summaryShipping)).getText().trim();
    }

    public String getSummaryTotalText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(summaryTotal)).getText().trim();
    }

    public int getHeaderCartCount() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(headerBagBadge)).getText().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    public String getToastMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(infoToastMsg)).getText().trim();
    }

    public void proceedToCheckout() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(proceedCheckoutBtn));
        safeClick(btn);
        wait.until(ExpectedConditions.urlContains("checkout.html"));
    }

    private By cartItemById(String productId) {
        return By.cssSelector(".cart-item[data-id='" + productId + "']");
    }

    private By qtyNumberById(String productId) {
        return By.cssSelector(".cart-item[data-id='" + productId + "'] .qty-number");
    }

    private By lineTotalById(String productId) {
        return By.cssSelector(".cart-item[data-id='" + productId + "'] .cart-item-total span");
    }

    private By plusBtnById(String productId) {
        return By.cssSelector(".btn-plus[data-id='" + productId + "']");
    }

    private By minusBtnById(String productId) {
        return By.cssSelector(".btn-minus[data-id='" + productId + "']");
    }

    private By removeBtnById(String productId) {
        return By.cssSelector(".cart-item-remove[data-id='" + productId + "']");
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
