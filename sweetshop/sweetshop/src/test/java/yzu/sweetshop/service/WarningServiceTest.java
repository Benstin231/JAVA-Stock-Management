package yzu.sweetshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import yzu.sweetshop.dto.response.StockResponse;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("WarningService 單元測試")
class WarningServiceTest {

    private WarningService warningService;

    @BeforeEach
    void setUp() {
        warningService = new WarningService();
    }

    @Test
    @DisplayName("檢查低庫存 - 應返回庫存 <= 5 的商品")
    void checkLowStock_shouldReturnLowStockProducts() {
        List<StockResponse> stocks = Arrays.asList(
                StockResponse.builder().id(1L).name("商品1").stock(3).build(),
                StockResponse.builder().id(2L).name("商品2").stock(10).build(),
                StockResponse.builder().id(3L).name("商品3").stock(5).build(),
                StockResponse.builder().id(4L).name("商品4").stock(1).build()
        );

        List<StockResponse> lowStock = warningService.checkLowStock(stocks);

        assertEquals(3, lowStock.size());
        assertTrue(lowStock.stream().allMatch(s -> s.getStock() <= 5));
    }

    @Test
    @DisplayName("檢查低庫存 - 空列表應返回空")
    void checkLowStock_emptyList_shouldReturnEmpty() {
        List<StockResponse> lowStock = warningService.checkLowStock(List.of());

        assertTrue(lowStock.isEmpty());
    }

    @Test
    @DisplayName("檢查即期品 - 應返回 30 天內到期或已過期的商品")
    void checkExpiredOrNearlyExpired_shouldReturnExpiringProducts() {
        LocalDate today = LocalDate.now();
        List<StockResponse> stocks = Arrays.asList(
                StockResponse.builder().id(1L).name("已過期").expireDate(today.minusDays(1)).build(),
                StockResponse.builder().id(2L).name("明天到期").expireDate(today.plusDays(1)).build(),
                StockResponse.builder().id(3L).name("30天後到期").expireDate(today.plusDays(30)).build(),
                StockResponse.builder().id(4L).name("60天後到期").expireDate(today.plusDays(60)).build(),
                StockResponse.builder().id(5L).name("無到期日").expireDate(null).build()
        );

        List<StockResponse> expiring = warningService.checkExpiredOrNearlyExpired(stocks);

        assertEquals(3, expiring.size());
        assertFalse(expiring.stream().anyMatch(s -> s.getName().equals("60天後到期")));
        assertFalse(expiring.stream().anyMatch(s -> s.getName().equals("無到期日")));
    }

    @Test
    @DisplayName("檢查過期品 - 應只返回已過期或當天到期的商品")
    void checkExpired_shouldReturnOnlyExpiredProducts() {
        LocalDate today = LocalDate.now();
        List<StockResponse> stocks = Arrays.asList(
                StockResponse.builder().id(1L).name("已過期").expireDate(today.minusDays(5)).build(),
                StockResponse.builder().id(2L).name("今天到期").expireDate(today).build(),
                StockResponse.builder().id(3L).name("明天到期").expireDate(today.plusDays(1)).build(),
                StockResponse.builder().id(4L).name("無到期日").expireDate(null).build()
        );

        List<StockResponse> expired = warningService.checkExpired(stocks);

        assertEquals(2, expired.size());
        assertTrue(expired.stream().anyMatch(s -> s.getName().equals("已過期")));
        assertTrue(expired.stream().anyMatch(s -> s.getName().equals("今天到期")));
    }

    @Test
    @DisplayName("檢查過期品 - 無到期日商品應被過濾")
    void checkExpired_nullExpireDate_shouldBeFiltered() {
        List<StockResponse> stocks = List.of(
                StockResponse.builder().id(1L).name("無到期日").expireDate(null).stock(10).build()
        );

        List<StockResponse> expired = warningService.checkExpired(stocks);

        assertTrue(expired.isEmpty());
    }
}
