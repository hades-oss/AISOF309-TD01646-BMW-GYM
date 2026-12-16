package com.bmwgym.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object Model cho trang Cua hang (shop.html) va Chi tiet san pham (product-detail.html)
 * phuc vu thao tac them san pham vao gio hang tren website BMW-GYM.
 */
public class ShopPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By shopProductCard = By.cssSelector("#shop-grid article.product-card");
    private final By headerBagButton = By.cssSelector("button.bag");
    private final By headerBagBadge = By.cssSelector(".bag i");
    private final By cartToastVisible = By.cssSelector("#bmw-cart-toast.show");
    private final By cartToastMessage = By.cssSelector("#bmw-cart-toast.show .toast-msg");

    // Product detail selectors (product-detail.html)
    private final By detailTitle = By.cssSelector("h1.detail-title");
    private final By detailQtyMinusBtn = By.id("detail-qty-minus");
    private final By detailQtyPlusBtn = By.id("detail-qty-plus");
    private final By detailQtyValue = By.id("detail-qty-val");
    private final By detailAddBtn = By.id("detail-add-btn");

    public ShopPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void openShop(String baseUrl) {
        driver.get(baseUrl + "/shop.html");
        wait.until(ExpectedConditions.presenceOfElementLocated(shopProductCard));
    }

    public void openProductDetail(String baseUrl, String productId) {
        driver.get(baseUrl + "/product-detail.html?id=" + productId);
        wait.until(ExpectedConditions.visibilityOfElementLocated(detailAddBtn));
    }

    /**
     * Them nhanh 1 san pham vao gio hang tu danh sach cua hang (shop.html).
     */
    public void quickAddProduct(String productId) {
        int beforeCount = getHeaderCartCount();
        By cardLocator = By.cssSelector("#shop-grid article.product-card[data-id='" + productId + "']");
        WebElement card = wait.until(ExpectedConditions.visibilityOfElementLocated(cardLocator));
        scrollToCenter(card);

        // Hover de CSS slide-up hien thi nut .quick-add
        new Actions(driver).moveToElement(card).perform();

        WebElement addBtn = card.findElement(By.cssSelector("button.quick-add"));
        safeClick(addBtn);

        wait.until(d -> getHeaderCartCount() > beforeCount);
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartToastVisible));
    }

    public String getDetailProductTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(detailTitle)).getText().trim();
    }

    public int getDetailQuantity() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(detailQtyValue)).getText().trim();
        return Integer.parseInt(text);
    }

    public void increaseDetailQuantity(int times) {
        for (int i = 0; i < times; i++) {
            int before = getDetailQuantity();
            WebElement plusBtn = wait.until(ExpectedConditions.presenceOfElementLocated(detailQtyPlusBtn));
            if (!plusBtn.isEnabled()) {
                break;
            }
            safeClick(plusBtn);
            wait.until(d -> getDetailQuantity() == before + 1 || !d.findElement(detailQtyPlusBtn).isEnabled());
        }
    }

    public void decreaseDetailQuantity(int times) {
        for (int i = 0; i < times; i++) {
            int before = getDetailQuantity();
            WebElement minusBtn = wait.until(ExpectedConditions.presenceOfElementLocated(detailQtyMinusBtn));
            safeClick(minusBtn);
            if (before > 1) {
                wait.until(d -> getDetailQuantity() == before - 1);
            }
        }
    }

    public boolean isDetailQtyPlusDisabled() {
        WebElement plusBtn = wait.until(ExpectedConditions.presenceOfElementLocated(detailQtyPlusBtn));
        return !plusBtn.isEnabled() || plusBtn.getAttribute("disabled") != null;
    }

    public void clickAddToCartOnDetail() {
        int beforeCount = getHeaderCartCount();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(detailAddBtn));
        safeClick(btn);

        wait.until(d -> getHeaderCartCount() > beforeCount);
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartToastVisible));
    }

    public int getHeaderCartCount() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(headerBagBadge)).getText().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    public String getToastMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(cartToastMessage)).getText().trim();
    }

    public void clickHeaderCartIcon() {
        WebElement bag = wait.until(ExpectedConditions.elementToBeClickable(headerBagButton));
        safeClick(bag);
        wait.until(ExpectedConditions.urlContains("cart.html"));
    }

    private void safeClick(WebElement element) {
        scrollToCenter(element);
        try {
            element.click();
        } catch (ElementNotInteractableException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }
}
