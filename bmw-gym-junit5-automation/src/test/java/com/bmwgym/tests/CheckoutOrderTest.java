package com.bmwgym.tests;

import com.bmwgym.base.BaseTest;
import com.bmwgym.pages.CartPage;
import com.bmwgym.pages.CheckoutPage;
import com.bmwgym.pages.LoginPage;
import com.bmwgym.pages.RegisterPage;
import com.bmwgym.pages.ShopPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bo kiem thu tu dong chuc nang Dat hang & Thanh toan (checkout.html, order-success.html,
 * payment-qr.html, orders.html) tren website BMW-GYM.
 * Bao phu Business Rules: BR-03, BR-13, BR-18, BR-19.
 */
@Tag("regression")
public class CheckoutOrderTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_ORD_01 - Dat hang COD hop le tu gio hang (duoi 1.500.000d), xoa gio hang, luu lich su & tru kho (BR-18, BR-19)")
    public void testPlaceCodOrderSuccessFromCart() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1"); // 690.000d, stock mac dinh 50

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        cartPage.proceedToCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);
        assertTrue(checkoutPage.isCheckoutFormDisplayed(), "Form dat hang phai hien thi");
        assertEquals("35.000₫", checkoutPage.getShippingFeeText(),
                "Don hang duoi 1.500.000d phai tinh phi van chuyen 35.000₫ (BR-18)");
        assertEquals("725.000₫", checkoutPage.getFinalTotalText(),
                "Tong cong phai bang 690.000 + 35.000 = 725.000₫");

        checkoutPage.fillShippingInfo(
                "Pham Quoc Tu",
                "0905123456",
                "137 Nguyen Thi Thap, Hai Chau, Da Nang",
                "Giao gio hanh chinh"
        );
        checkoutPage.selectPaymentMethodCod();
        checkoutPage.submitOrder();

        checkoutPage.waitForOrderSuccessPage();
        String orderId = checkoutPage.getOrderIdFromCurrentUrl();
        assertTrue(orderId.startsWith("BMW") && orderId.length() >= 10,
                "Ma don hang phai bat dau bang 'BMW', thuc te: " + orderId);
        assertTrue(checkoutPage.getOrderSuccessHeading().contains("Đặt hàng thành công"),
                "Tieu de xac nhan dat hang khong khop");

        String meta = checkoutPage.getOrderSuccessMetaText();
        assertTrue(meta.contains(orderId), "Thong tin xac nhan phai hien thi ma don " + orderId);
        assertTrue(meta.contains("Pham Quoc Tu"), "Thong tin xac nhan phai hien thi ten nguoi nhan");
        assertTrue(meta.contains("0905123456"), "Thong tin xac nhan phai hien thi so dien thoai");
        assertTrue(meta.contains("COD"), "Phuong thuc thanh toan phai hien thi COD");
        assertTrue(meta.contains("725.000₫"), "Tong thanh toan phai hien thi 725.000₫");

        // Kiem tra gio hang da duoc lam rong sau khi dat hang thanh cong
        cartPage.open(baseUrl);
        assertTrue(cartPage.isCartEmpty(), "Gio hang phai tu dong rong sau khi dat hang thanh cong");
        assertEquals(0, cartPage.getHeaderCartCount());

        // Kiem tra ton kho p1 da tru 1 don vi (50 -> 49) theo BR-19
        Long remainingStock = (Long) ((JavascriptExecutor) driver).executeScript(
                "var list = JSON.parse(localStorage.getItem('bmw_products') || '[]');" +
                "var p = list.find(function(x){ return x.id === 'p1'; });" +
                "return p ? p.stock : -1;");
        assertEquals(49L, remainingStock, "Ton kho san pham p1 phai giam tu 50 xuong 49 sau khi tao don (BR-19)");

        // Kiem tra don hang da xuat hien trong trang lich su orders.html
        checkoutPage.openOrdersHistory(baseUrl);
        assertTrue(checkoutPage.isOrderDisplayedInHistory(orderId),
                "Don hang " + orderId + " phai xuat hien trong trang orders.html");
        assertTrue(checkoutPage.getOrderCardText(orderId).contains("725.000₫"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ORD_02 - Dat hang thanh toan QR (don >= 1.500.000d Mien phi ship) va xac nhan chuyen khoan (BR-18, BR-19)")
    public void testPlaceQrOrderFreeShippingAndConfirmPayment() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p4"); // 2.500.000d (>= 1.500.000d -> Free ship)

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        cartPage.proceedToCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);
        assertTrue(checkoutPage.getShippingFeeText().contains("MIỄN PHÍ"),
                "Don tu 1.500.000d tro len phai duoc MIỄN PHÍ van chuyen (BR-18)");
        assertEquals("2.500.000₫", checkoutPage.getFinalTotalText());

        checkoutPage.fillShippingInfo(
                "Tran Minh Khoa",
                "0912345678",
                "255 Le Duan, Thanh Khe, Da Nang",
                "Chuyen khoan QR MB Bank"
        );
        checkoutPage.selectPaymentMethodQr();
        checkoutPage.submitOrder();

        // Chuyen huong sang payment-qr.html?orderId=BMW...
        checkoutPage.waitForPaymentQrPage();
        String orderId = checkoutPage.getOrderIdFromCurrentUrl();
        assertTrue(orderId.startsWith("BMW"), "Ma don hang QR phai bat dau bang BMW");
        assertEquals("2.500.000₫", checkoutPage.getQrAmountText());
        assertTrue(checkoutPage.getQrStatusBadgeText().contains("Chờ chuyển khoản"));

        // Mo phong xac nhan da chuyen khoan QR
        checkoutPage.confirmSimulatedQrPayment();
        assertTrue(checkoutPage.getQrSuccessHeading().contains("THANH TOÁN THÀNH CÔNG"));
        String qrMeta = checkoutPage.getQrSuccessMetaText();
        assertTrue(qrMeta.contains(orderId));
        assertTrue(qrMeta.contains("ĐÃ THANH TOÁN"));

        // Kiem tra trang thai don hang trong orders.html da cap nhat DA THANH TOAN
        checkoutPage.openOrdersHistory(baseUrl);
        assertTrue(checkoutPage.isOrderDisplayedInHistory(orderId));
        assertTrue(checkoutPage.getOrderCardText(orderId).contains("ĐÃ THANH TOÁN"));
    }

    @Test
    @DisplayName("TC_ORD_03 - Dat hang bo trong toan bo thong tin bat buoc hien thi day du thong bao loi validate")
    public void testCheckoutEmptyRequiredFieldsValidation() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1");

        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);
        checkoutPage.open(baseUrl);
        checkoutPage.fillShippingInfo("", "", "", "");
        checkoutPage.submitOrder();

        // Van o lai trang checkout.html va hien thi ca 3 loi bat buoc
        assertTrue(driver.getCurrentUrl().contains("checkout.html"),
                "Khong duoc chuyen trang khi thieu thong tin bat buoc");
        assertTrue(checkoutPage.getFullNameError().contains("họ và tên"),
                "Phai bao loi thieu ho ten: " + checkoutPage.getFullNameError());
        assertTrue(checkoutPage.getPhoneError().contains("không được để trống"),
                "Phai bao loi thieu so dien thoai: " + checkoutPage.getPhoneError());
        assertTrue(checkoutPage.getAddressError().contains("địa chỉ"),
                "Phai bao loi thieu dia chi: " + checkoutPage.getAddressError());

        // Gio hang phai duoc giu nguyen, khong bi xoa khi dat hang that bai
        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        assertFalse(cartPage.isCartEmpty(), "Gio hang khong duoc xoa khi validate form dat hang that bai");
    }

    @Test
    @DisplayName("TC_ORD_04 - Dat hang voi so dien thoai khong hop le (chu cai, +84, sai do dai) bi chan (BR-03)")
    public void testCheckoutInvalidPhoneValidation() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1");

        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);
        checkoutPage.open(baseUrl);

        // 1. SDT chua ky tu chu
        checkoutPage.fillShippingInfo("Nguyen Van A", "0905abc123", "137 Nguyen Thi Thap, Da Nang", "");
        checkoutPage.submitOrder();
        String nonDigitErr = checkoutPage.getPhoneError();
        assertTrue(nonDigitErr.contains("chữ số"),
                "Phai chan SDT chua ky tu chu, thuc te: " + nonDigitErr);

        // 2. SDT nhap kem tien to ma quoc gia +84
        checkoutPage.fillShippingInfo("Nguyen Van A", "+84905123456", "137 Nguyen Thi Thap, Da Nang", "");
        checkoutPage.submitOrder();
        String prefixErr = checkoutPage.getPhoneError();
        assertTrue(prefixErr.toLowerCase().contains("mã quốc gia"),
                "Phai chan SDT nhap kem tien to +84 (BR-03), thuc te: " + prefixErr);

        // 3. SDT Viet Nam thieu chu so (chi 6 so)
        checkoutPage.fillShippingInfo("Nguyen Van A", "090512", "137 Nguyen Thi Thap, Da Nang", "");
        checkoutPage.submitOrder();
        String shortErr = checkoutPage.getPhoneError();
        assertTrue(shortErr.contains("10 chữ số"),
                "Phai chan SDT VN thieu chu so, thuc te: " + shortErr);
        assertTrue(driver.getCurrentUrl().contains("checkout.html"));
    }

    @Test
    @DisplayName("TC_ORD_05 - Truy cap trang thanh toan (checkout.html) khi gio hang trong hien thi chan dat hang")
    public void testCheckoutBlockedWhenCartIsEmpty() {
        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);
        checkoutPage.open(baseUrl);

        assertTrue(checkoutPage.isEmptyCartStateDisplayed(),
                "Phai hien thi man hinh gio hang trong tren checkout.html khi chua co san pham");
        assertFalse(checkoutPage.isCheckoutFormDisplayed(),
                "Khong duoc hien thi form dat hang khi gio hang trong");
        assertEquals("GIỎ HÀNG CỦA BẠN ĐANG TRỐNG", checkoutPage.getEmptyStateHeading());
        assertTrue(checkoutPage.hasContinueShoppingLink(),
                "Phai co nut dieu huong quay lai trang shop.html");
    }

    @Test
    @DisplayName("TC_ORD_06 - Khach hang da dang nhap duoc tu dong dien thong tin tren Checkout va gan don vao tai khoan")
    public void testLoggedInCustomerAutoFillAndOrderTracking() {
        // 1. Dang ky & dang nhap tai khoan Customer moi
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);
        String uniqueUser = "buyer_" + (System.currentTimeMillis() % 100000);
        registerPage.fillRegistrationForm(
                "Le Hoang Nam",
                uniqueUser,
                uniqueUser + "@bmwgym.vn",
                "VN",
                "0935112233",
                "BmwGym2026",
                "BmwGym2026",
                true
        );
        registerPage.submit();
        wait.until(ExpectedConditions.urlContains("login.html"));

        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.login(uniqueUser, "BmwGym2026");
        wait.until(ExpectedConditions.urlContains("index.html"));

        // 2. Them san pham p7 (320.000d) va vao checkout.html
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p7");

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        cartPage.proceedToCheckout();

        // 3. Xac minh thong tin nguoi mua duoc tu dong dien tu phien dang nhap
        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);
        assertEquals("Le Hoang Nam", checkoutPage.getFullNameValue(),
                "O ho ten phai duoc tu dong dien tu tai khoan dang dang nhap");
        assertEquals("0935112233", checkoutPage.getPhoneValue(),
                "O so dien thoai phai duoc tu dong dien tu tai khoan dang dang nhap");

        // 4. Dien dia chi, dat hang COD (320.000 + 35.000 = 355.000d) va kiem tra lich su don cua tai khoan
        checkoutPage.fillAddress("48 Cao Thang, Hai Chau, Da Nang");
        checkoutPage.selectPaymentMethodCod();
        checkoutPage.submitOrder();

        checkoutPage.waitForOrderSuccessPage();
        String orderId = checkoutPage.getOrderIdFromCurrentUrl();
        assertTrue(checkoutPage.getOrderSuccessMetaText().contains("355.000₫"));

        checkoutPage.openOrdersHistory(baseUrl);
        assertTrue(checkoutPage.isOrderDisplayedInHistory(orderId),
                "Don hang phai duoc gan va hien thi trong lich su don cua tai khoan " + uniqueUser);
    }
}
