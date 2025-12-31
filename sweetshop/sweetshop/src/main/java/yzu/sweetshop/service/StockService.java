package yzu.sweetshop.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import yzu.sweetshop.dto.request.StockInboundRequest;
import yzu.sweetshop.dto.request.StockItemRequest;
import yzu.sweetshop.dto.request.StockOutboundRequest;
import yzu.sweetshop.dto.response.BatchOperationResponse;
import yzu.sweetshop.dto.response.ExchangeRateResponse;
import yzu.sweetshop.dto.response.StockResponse;
import yzu.sweetshop.dto.response.ValuationResponse;
import yzu.sweetshop.model.Product;
import yzu.sweetshop.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final ProductRepository productRepository;
    private final ExchangeRateService exchangeRateService;

    public StockResponse getStock(Long productId) {
        log.info("查詢商品庫存 - ProductID: {}", productId);
        Product product = productRepository.getById(productId);
        return StockResponse.from(product);
    }

    public List<StockResponse> getAllStocks() {
        log.info("查詢所有商品庫存");
        return productRepository.findAll().stream()
                .map(StockResponse::from)
                .collect(Collectors.toList());
    }

    public BatchOperationResponse processInbound(StockInboundRequest request) {
        log.info("處理入庫請求 - 項目數量: {}", request.getItems().size());

        List<BatchOperationResponse.OperationResult> results = request.getItems().stream()
                .map(item -> processInboundItem(item))
                .collect(Collectors.toList());

        long successCount = results.stream().filter(r -> "SUCCESS".equals(r.getStatus())).count();
        long failureCount = results.size() - successCount;

        log.info("入庫處理完成 - 成功: {}, 失敗: {}", successCount, failureCount);

        return BatchOperationResponse.builder()
                .results(results)
                .successCount((int) successCount)
                .failureCount((int) failureCount)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private BatchOperationResponse.OperationResult processInboundItem(StockItemRequest item) {
        try {
            log.info("入庫 - ProductID: {}, 數量: {}, 備註: {}",
                    item.getProductId(), item.getQuantity(), item.getNote());

            Product product = productRepository.updateStock(item.getProductId(), item.getQuantity());
            return BatchOperationResponse.OperationResult.success(product.getId(), product.getStock());
        } catch (yzu.sweetshop.exception.ProductNotFoundException e) {
            log.warn("入庫失敗 - 商品不存在 - ProductID: {}", item.getProductId());
            return BatchOperationResponse.OperationResult.failure(item.getProductId(), e.getMessage());
        } catch (yzu.sweetshop.exception.InsufficientStockException e) {
            log.warn("入庫失敗 - 庫存不足 - ProductID: {}, 原因: {}", item.getProductId(), e.getMessage());
            return BatchOperationResponse.OperationResult.failure(item.getProductId(), e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("入庫失敗 - 參數錯誤 - ProductID: {}, 原因: {}", item.getProductId(), e.getMessage());
            return BatchOperationResponse.OperationResult.failure(item.getProductId(), e.getMessage());
        }
    }

    public BatchOperationResponse processOutbound(StockOutboundRequest request) {
        log.info("處理出庫請求 - 項目數量: {}", request.getItems().size());

        List<BatchOperationResponse.OperationResult> results = request.getItems().stream()
                .map(item -> processOutboundItem(item))
                .collect(Collectors.toList());

        long successCount = results.stream().filter(r -> "SUCCESS".equals(r.getStatus())).count();
        long failureCount = results.size() - successCount;

        log.info("出庫處理完成 - 成功: {}, 失敗: {}", successCount, failureCount);

        return BatchOperationResponse.builder()
                .results(results)
                .successCount((int) successCount)
                .failureCount((int) failureCount)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private BatchOperationResponse.OperationResult processOutboundItem(StockItemRequest item) {
        try {
            log.info("出庫 - ProductID: {}, 數量: {}, 備註: {}",
                    item.getProductId(), item.getQuantity(), item.getNote());

            Product product = productRepository.updateStock(item.getProductId(), -item.getQuantity());
            return BatchOperationResponse.OperationResult.success(product.getId(), product.getStock());
        } catch (yzu.sweetshop.exception.ProductNotFoundException e) {
            log.warn("出庫失敗 - 商品不存在 - ProductID: {}", item.getProductId());
            return BatchOperationResponse.OperationResult.failure(item.getProductId(), e.getMessage());
        } catch (yzu.sweetshop.exception.InsufficientStockException e) {
            log.warn("出庫失敗 - 庫存不足 - ProductID: {}, 原因: {}", item.getProductId(), e.getMessage());
            return BatchOperationResponse.OperationResult.failure(item.getProductId(), e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("出庫失敗 - 參數錯誤 - ProductID: {}, 原因: {}", item.getProductId(), e.getMessage());
            return BatchOperationResponse.OperationResult.failure(item.getProductId(), e.getMessage());
        }
    }

    public StockResponse adjustStock(Long productId, Integer newStock) {
        log.info("調整庫存 - ProductID: {}, 新庫存: {}", productId, newStock);
        Product product = productRepository.setStock(productId, newStock);
        return StockResponse.from(product);
    }

    public ValuationResponse calculateValuation() {
        log.info("計算庫存估值");

        List<ValuationResponse.ProductValuation> valuations = productRepository.findAll().stream()
        	    .map(product -> {
        	        long totalValue = (long) product.getPrice() * product.getStock();
        	        return ValuationResponse.ProductValuation.builder()
        	                .productId(product.getId())
        	                .name(product.getName())
        	                .price(product.getPrice())
        	                .stock(product.getStock())
        	                .totalValue(totalValue)
        	                .build();
        	    })
        	    .collect(Collectors.toList());


        long totalValue = valuations.stream()
                .mapToLong(ValuationResponse.ProductValuation::getTotalValue)
                .sum();

        log.info("庫存估值計算完成 - 總價值: {}", totalValue);

        return ValuationResponse.builder()
                .products(valuations)
                .totalValue(totalValue)
                .build();
    }

    public List<ExchangeRateResponse> getExchangeRates() {
        log.info("取得匯率資訊");
        return exchangeRateService.getExchangeRates();
    }
}
