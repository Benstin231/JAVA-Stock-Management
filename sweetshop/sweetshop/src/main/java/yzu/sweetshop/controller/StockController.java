package yzu.sweetshop.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import yzu.sweetshop.dto.request.StockInboundRequest;
import yzu.sweetshop.dto.request.StockOutboundRequest;
import yzu.sweetshop.dto.response.BatchOperationResponse;
import yzu.sweetshop.dto.response.ExchangeRateResponse;
import yzu.sweetshop.dto.response.StockResponse;
import yzu.sweetshop.dto.response.ValuationResponse;
import yzu.sweetshop.service.StockService;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
@Slf4j
@Validated
public class StockController {

    private final StockService stockService;

    @GetMapping
    public ResponseEntity<List<StockResponse>> getAllStocks() {
        log.info("API請求 - GET /api/stocks");
        List<StockResponse> response = stockService.getAllStocks();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<StockResponse> getStock(@PathVariable Long productId) {
        log.info("API請求 - GET /api/stocks/{}", productId);
        StockResponse response = stockService.getStock(productId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/inbound")
    public ResponseEntity<BatchOperationResponse> inbound(@Valid @RequestBody StockInboundRequest request) {
        log.info("API請求 - POST /api/stocks/inbound - 項目數: {}", request.getItems().size());
        BatchOperationResponse response = stockService.processInbound(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/outbound")
    public ResponseEntity<BatchOperationResponse> outbound(@Valid @RequestBody StockOutboundRequest request) {
        log.info("API請求 - POST /api/stocks/outbound - 項目數: {}", request.getItems().size());
        BatchOperationResponse response = stockService.processOutbound(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<StockResponse> adjustStock(
            @PathVariable Long productId,
            @RequestParam @NotNull @Positive Integer stock) {
        log.info("API請求 - PUT /api/stocks/{} - 新庫存: {}", productId, stock);
        StockResponse response = stockService.adjustStock(productId, stock);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/valuation")
    public ResponseEntity<ValuationResponse> getValuation() {
        log.info("API請求 - GET /api/stocks/valuation");
        ValuationResponse response = stockService.calculateValuation();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exchange-rates")
    public ResponseEntity<List<ExchangeRateResponse>> getExchangeRates() {
        log.info("API請求 - GET /api/stocks/exchange-rates");
        List<ExchangeRateResponse> response = stockService.getExchangeRates();
        return ResponseEntity.ok(response);
    }
}
