package yzu.sweetshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import yzu.sweetshop.dto.request.StockInboundRequest;
import yzu.sweetshop.dto.request.StockItemRequest;
import yzu.sweetshop.dto.request.StockOutboundRequest;
import yzu.sweetshop.dto.response.BatchOperationResponse;
import yzu.sweetshop.dto.response.StockResponse;
import yzu.sweetshop.dto.response.ValuationResponse;
import yzu.sweetshop.exception.InsufficientStockException;
import yzu.sweetshop.exception.ProductNotFoundException;
import yzu.sweetshop.model.Product;
import yzu.sweetshop.repository.ProductRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StockService 單元測試")
class StockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private StockService stockService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("測試商品")
                .price(100)
                .stock(50)
                .expireDate(LocalDate.now().plusDays(30))
                .build();
    }

    @Test
    @DisplayName("查詢單一商品庫存 - 應返回正確的商品資訊")
    void getStock_shouldReturnStockResponse() {
        when(productRepository.getById(1L)).thenReturn(testProduct);

        StockResponse response = stockService.getStock(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("測試商品", response.getName());
        assertEquals(50, response.getStock());
    }

    @Test
    @DisplayName("查詢所有商品庫存 - 應返回所有商品")
    void getAllStocks_shouldReturnAllProducts() {
        Product product2 = Product.builder()
                .id(2L)
                .name("商品2")
                .price(200)
                .stock(30)
                .build();
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct, product2));

        List<StockResponse> responses = stockService.getAllStocks();

        assertEquals(2, responses.size());
    }

    @Test
    @DisplayName("入庫處理 - 成功入庫應增加庫存")
    void processInbound_success_shouldIncreaseStock() {
        StockItemRequest item = StockItemRequest.builder()
                .productId(1L)
                .quantity(10)
                .note("入庫測試")
                .build();
        StockInboundRequest request = StockInboundRequest.builder()
                .items(List.of(item))
                .build();

        Product updatedProduct = Product.builder()
                .id(1L)
                .name("測試商品")
                .price(100)
                .stock(60)
                .build();
        when(productRepository.updateStock(1L, 10)).thenReturn(updatedProduct);

        BatchOperationResponse response = stockService.processInbound(request);

        assertEquals(1, response.getSuccessCount());
        assertEquals(0, response.getFailureCount());
        assertEquals(60, response.getResults().get(0).getNewStock());
    }

    @Test
    @DisplayName("入庫處理 - 商品不存在應記錄失敗")
    void processInbound_productNotFound_shouldRecordFailure() {
        StockItemRequest item = StockItemRequest.builder()
                .productId(999L)
                .quantity(10)
                .build();
        StockInboundRequest request = StockInboundRequest.builder()
                .items(List.of(item))
                .build();

        when(productRepository.updateStock(eq(999L), anyInt()))
                .thenThrow(new ProductNotFoundException(999L));

        BatchOperationResponse response = stockService.processInbound(request);

        assertEquals(0, response.getSuccessCount());
        assertEquals(1, response.getFailureCount());
        assertEquals("FAILURE", response.getResults().get(0).getStatus());
    }

    @Test
    @DisplayName("出庫處理 - 成功出庫應減少庫存")
    void processOutbound_success_shouldDecreaseStock() {
        StockItemRequest item = StockItemRequest.builder()
                .productId(1L)
                .quantity(5)
                .note("出庫測試")
                .build();
        StockOutboundRequest request = StockOutboundRequest.builder()
                .items(List.of(item))
                .build();

        Product updatedProduct = Product.builder()
                .id(1L)
                .name("測試商品")
                .price(100)
                .stock(45)
                .build();
        when(productRepository.updateStock(1L, -5)).thenReturn(updatedProduct);

        BatchOperationResponse response = stockService.processOutbound(request);

        assertEquals(1, response.getSuccessCount());
        assertEquals(0, response.getFailureCount());
        assertEquals(45, response.getResults().get(0).getNewStock());
    }

    @Test
    @DisplayName("出庫處理 - 庫存不足應記錄失敗")
    void processOutbound_insufficientStock_shouldRecordFailure() {
        StockItemRequest item = StockItemRequest.builder()
                .productId(1L)
                .quantity(100)
                .build();
        StockOutboundRequest request = StockOutboundRequest.builder()
                .items(List.of(item))
                .build();

        when(productRepository.updateStock(1L, -100))
                .thenThrow(new InsufficientStockException(1L, 100, 50));

        BatchOperationResponse response = stockService.processOutbound(request);

        assertEquals(0, response.getSuccessCount());
        assertEquals(1, response.getFailureCount());
    }

    @Test
    @DisplayName("批次操作 - 混合成功與失敗應正確計數")
    void processBatch_mixedResults_shouldCountCorrectly() {
        StockItemRequest successItem = StockItemRequest.builder()
                .productId(1L)
                .quantity(5)
                .build();
        StockItemRequest failItem = StockItemRequest.builder()
                .productId(999L)
                .quantity(10)
                .build();
        StockInboundRequest request = StockInboundRequest.builder()
                .items(Arrays.asList(successItem, failItem))
                .build();

        Product updatedProduct = Product.builder().id(1L).stock(55).build();
        when(productRepository.updateStock(1L, 5)).thenReturn(updatedProduct);
        when(productRepository.updateStock(eq(999L), anyInt()))
                .thenThrow(new ProductNotFoundException(999L));

        BatchOperationResponse response = stockService.processInbound(request);

        assertEquals(1, response.getSuccessCount());
        assertEquals(1, response.getFailureCount());
        assertEquals(2, response.getResults().size());
    }

    @Test
    @DisplayName("調整庫存 - 應設定為指定數量")
    void adjustStock_shouldSetToNewValue() {
        Product adjustedProduct = Product.builder()
                .id(1L)
                .name("測試商品")
                .price(100)
                .stock(25)
                .build();
        when(productRepository.setStock(1L, 25)).thenReturn(adjustedProduct);

        StockResponse response = stockService.adjustStock(1L, 25);

        assertEquals(25, response.getStock());
        verify(productRepository).setStock(1L, 25);
    }

    @Test
    @DisplayName("計算估值 - 應正確計算總價值")
    void calculateValuation_shouldCalculateTotalValue() {
        Product product1 = Product.builder()
                .id(1L)
                .name("商品1")
                .price(100)
                .stock(10)
                .build();
        Product product2 = Product.builder()
                .id(2L)
                .name("商品2")
                .price(200)
                .stock(5)
                .build();
        when(productRepository.findAll()).thenReturn(Arrays.asList(product1, product2));

        ValuationResponse response = stockService.calculateValuation();

        assertEquals(2, response.getProducts().size());
        // 100*10 + 200*5 = 2000
        assertEquals(2000L, response.getTotalValue());
    }
}
