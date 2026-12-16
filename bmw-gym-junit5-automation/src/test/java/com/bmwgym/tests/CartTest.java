package com.bmwgym.tests;

import com.bmwgym.base.BaseTest;
import com.bmwgym.pages.CartPage;
import com.bmwgym.pages.ShopPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bo kiem thu tu dong chuc nang Gio hang (shop.html, product-detail.html, cart.html)
 * tren website BMW-GYM. Bao phu Business Rules: BR-13, BR-18.
 */
@Tag("regression")
public class CartTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_CART_01 - Them san pham vao gio hang tu trang Cua hang va Chi tiet san pham (BR-13)")
    public void testAddProductsToCartFromShopAndDetail() {
        ShopPage shopPage = new ShopPage(driver, wait);
        // 1. Them nhanh p1 (690.000d) tu shop.html
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1");
        assertEquals(1, shopPage.getHeaderCartCount(), "Badge gio hang phai tang len 1 sau khi them p1");
        assertTrue(shopPage.getToastMessage().toUpperCase().contains("ĐÃ THÊM"),
                "Phai hien thi thong bao toast da them san pham vao gio hang");

        // 2. Them p2 (590.000d) voi so luong 2 tu product-detail.html?id=p2
        shopPage.openProductDetail(baseUrl, "p2");
        shopPage.increaseDetailQuantity(1);
        assertEquals(2, shopPage.getDetailQuantity(), "So luong chon tren trang chi tiet phai la 2");
        shopPage.clickAddToCartOnDetail();
        assertEquals(3, shopPage.getHeaderCartCount(), "Badge gio hang phai cap nhat thanh 3");

        // 3. Mo gio hang qua icon .bag va kiem tra tong so luong & tong tien (690.000 + 2*590.000 = 1.870.000d)
        shopPage.clickHeaderCartIcon();
        CartPage cartPage = new CartPage(driver, wait);
        assertFalse(cartPage.isCartEmpty(), "Gio hang khong duoc rong");
        assertEquals(2, cartPage.getCartItemCount(), "Gio hang phai co 2 dong san pham khac nhau");
        assertTrue(cartPage.isProductInCart("p1"), "San pham p1 phai co trong gio hang");
        assertTrue(cartPage.isProductInCart("p2"), "San pham p2 phai co trong gio hang");
        assertEquals(1, cartPage.getProductQuantity("p1"));
        assertEquals(2, cartPage.getProductQuantity("p2"));
        assertEquals(3, cartPage.getSummaryTotalQuantity(), "Tong so luong tren summary phai bang 3");
        assertEquals("1.870.000₫", cartPage.getSummarySubtotalText(), "Tam tinh phai bang 1.870.000₫");
        assertEquals("1.870.000₫", cartPage.getSummaryTotalText(), "Tong tien phai bang 1.870.000₫");
        assertTrue(cartPage.getSummaryShippingText().contains("MIỄN PHÍ"),
                "Don >= 1.500.000d phai hien thi MIỄN PHÍ van chuyen (BR-18)");
    }

    @Test
    @DisplayName("TC_CART_02 - Tang/giam so luong trong gio hang, cap nhat tong tien va chan giam duoi 1 (BR-13 BVA)")
    public void testIncreaseDecreaseQuantityAndMinBoundary() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1"); // p1 = 690.000d

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        assertEquals(1, cartPage.getProductQuantity("p1"));
        assertEquals("690.000₫", cartPage.getProductLineTotalText("p1"));

        // Tang 2 lan: 1 -> 2 -> 3 (3 * 690.000 = 2.070.000d)
        cartPage.increaseQuantity("p1");
        cartPage.increaseQuantity("p1");
        assertEquals(3, cartPage.getProductQuantity("p1"), "So luong p1 phai tang len 3");
        assertEquals("2.070.000₫", cartPage.getProductLineTotalText("p1"), "Thanh tien p1 phai la 2.070.000₫");
        assertEquals("2.070.000₫", cartPage.getSummaryTotalText(), "Tong tien gio hang phai la 2.070.000₫");
        assertEquals(3, cartPage.getHeaderCartCount(), "Badge header phai dong bo bang 3");

        // Giam 1 lan: 3 -> 2 (2 * 690.000 = 1.380.000d)
        cartPage.decreaseQuantity("p1");
        assertEquals(2, cartPage.getProductQuantity("p1"), "So luong p1 phai giam xuong 2");
        assertEquals("1.380.000₫", cartPage.getProductLineTotalText("p1"), "Thanh tien p1 phai la 1.380.000₫");
        assertEquals("1.380.000₫", cartPage.getSummaryTotalText(), "Tong tien gio hang phai la 1.380.000₫");
        assertEquals(2, cartPage.getHeaderCartCount(), "Badge header phai dong bo bang 2");

        // Giam ve 1 va bam giam tiep: phai giu nguyen o muc toi thieu 1 (BR-13)
        cartPage.decreaseQuantity("p1");
        assertEquals(1, cartPage.getProductQuantity("p1"));
        cartPage.decreaseQuantity("p1");
        assertEquals(1, cartPage.getProductQuantity("p1"), "So luong khong duoc giam duoi 1");
        assertEquals("690.000₫", cartPage.getSummaryTotalText());
    }

    @Test
    @DisplayName("TC_CART_03 - Xoa tung san pham khoi gio hang va chuyen ve trang thai gio hang trong (BR-13)")
    public void testRemoveSingleItemUntilCartEmpty() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1"); // 690.000d
        shopPage.quickAddProduct("p2"); // 590.000d

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        assertEquals(2, cartPage.getCartItemCount());
        assertEquals("1.280.000₫", cartPage.getSummaryTotalText());

        // Xoa san pham p1
        cartPage.removeProduct("p1");
        assertFalse(cartPage.isProductInCart("p1"), "San pham p1 phai bi xoa khoi gio hang");
        assertTrue(cartPage.isProductInCart("p2"), "San pham p2 van phai con trong gio hang");
        assertEquals(1, cartPage.getCartItemCount());
        assertEquals("590.000₫", cartPage.getSummaryTotalText(), "Tong tien phai cap nhat con 590.000₫");
        assertEquals(1, cartPage.getHeaderCartCount());

        // Xoa not p2 -> gio hang trong
        cartPage.removeProduct("p2");
        assertTrue(cartPage.isCartEmpty(), "Gio hang phai hien thi trang thai trong sau khi xoa het san pham");
        assertTrue(cartPage.getEmptyCartHeading().contains("TRỐNG"),
                "Tieu de gio hang trong khong khop: " + cartPage.getEmptyCartHeading());
        assertEquals(0, cartPage.getHeaderCartCount(), "Badge header phai ve 0");
    }

    @Test
    @DisplayName("TC_CART_04 - Lam rong toan bo gio hang bang nut XOA GIO HANG (BR-13)")
    public void testClearEntireCart() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openShop(baseUrl);
        shopPage.quickAddProduct("p1");
        shopPage.quickAddProduct("p3");

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        assertEquals(2, cartPage.getCartItemCount());

        cartPage.clearCartAndConfirm();

        assertTrue(cartPage.isCartEmpty(), "Trang thai gio hang trong phai hien thi sau khi bam XOA GIO HANG");
        assertEquals("GIỎ HÀNG CỦA BẠN ĐANG TRỐNG", cartPage.getEmptyCartHeading());
        assertEquals(0, cartPage.getHeaderCartCount(), "Badge gio hang phai reset ve 0");

        String storedCart = (String) ((JavascriptExecutor) driver)
                .executeScript("return window.localStorage.getItem('bmw_cart');");
        assertEquals("[]", storedCart, "Du lieu bmw_cart trong localStorage phai la mang rong []");
    }

    @Test
    @DisplayName("TC_CART_05 - Duy tri du lieu gio hang qua localStorage khi chuyen trang va tai lai trang (Reload)")
    public void testCartPersistenceAcrossNavigationAndReload() {
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openProductDetail(baseUrl, "p1");
        shopPage.increaseDetailQuantity(1); // qty = 2
        shopPage.clickAddToCartOnDetail();

        // Chuyen sang trang chu -> cua hang -> gio hang
        driver.get(baseUrl + "/index.html");
        assertEquals(2, shopPage.getHeaderCartCount(), "Badge gio hang tren index.html phai giu nguyen 2");

        shopPage.openShop(baseUrl);
        assertEquals(2, shopPage.getHeaderCartCount(), "Badge gio hang tren shop.html phai giu nguyen 2");

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        assertEquals(2, cartPage.getProductQuantity("p1"));
        assertEquals("1.380.000₫", cartPage.getSummaryTotalText());

        // Reload (F5) trang cart.html
        cartPage.reload();
        assertFalse(cartPage.isCartEmpty(), "Gio hang khong duoc mat du lieu sau khi reload trang");
        assertTrue(cartPage.isProductInCart("p1"));
        assertEquals(2, cartPage.getProductQuantity("p1"), "So luong p1 phai van la 2 sau reload");
        assertEquals("1.380.000₫", cartPage.getSummaryTotalText(), "Tong tien phai van la 1.380.000₫ sau reload");
        assertEquals(2, cartPage.getHeaderCartCount());
    }

    @Test
    @DisplayName("TC_CART_06 - Chan tang so luong vuot qua ton kho toi da maxStock trong gio hang (BR-13 BVA)")
    public void testCartMaxStockBoundaryValidation() {
        // San pham p4 (BMW Adjustable Dumbbells) co stock mac dinh = 15 trong js/products.js
        ShopPage shopPage = new ShopPage(driver, wait);
        shopPage.openProductDetail(baseUrl, "p4");
        shopPage.increaseDetailQuantity(14); // 1 -> 15
        assertEquals(15, shopPage.getDetailQuantity(), "So luong chon p4 phai dat bien toi da 15");
        assertTrue(shopPage.isDetailQtyPlusDisabled(), "Nut + tren trang chi tiet phai bi vo hieu hoa khi dat maxStock");
        shopPage.clickAddToCartOnDetail();

        CartPage cartPage = new CartPage(driver, wait);
        cartPage.open(baseUrl);
        assertEquals(15, cartPage.getProductQuantity("p4"));

        // Thu bam nut + trong gio hang khi da dat gioi han 15
        String warnMsg = cartPage.increaseQuantityExpectingStockWarning("p4");
        assertTrue(warnMsg.contains("15"),
                "Thong bao canh bao ton kho toi da phai chua con so 15, thuc te: " + warnMsg);
        assertEquals(15, cartPage.getProductQuantity("p4"), "So luong p4 khong duoc vuot qua 15");
    }
}
