package yzu.sweetshop.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(ProductNotFoundException ex) {
        log.warn("商品不存在: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.builder()
                .error(ex.getMessage())
                .code("PRODUCT_NOT_FOUND")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(CakeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCakeNotFound(CakeNotFoundException ex) {
        log.warn("蛋糕不存在: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.builder()
                .error(ex.getMessage())
                .code("CAKE_NOT_FOUND")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStock(InsufficientStockException ex) {
        log.warn("庫存不足: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.builder()
                .error(ex.getMessage())
                .code("INSUFFICIENT_STOCK")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ExchangeRateApiException.class)
    public ResponseEntity<ErrorResponse> handleExchangeRateApiError(ExchangeRateApiException ex) {
        log.error("匯率API錯誤: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.builder()
                .error(ex.getMessage())
                .code("EXCHANGE_RATE_API_ERROR")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage() != null ? error.getDefaultMessage() : "無效的值")
        );

        log.warn("驗證失敗: {}", errors);
        ErrorResponse error = ErrorResponse.builder()
                .error("請求驗證失敗")
                .code("VALIDATION_ERROR")
                .details(errors)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericError(Exception ex) {
        log.error("未預期的錯誤", ex);
        ErrorResponse error = ErrorResponse.builder()
                .error("發生未預期的錯誤")
                .code("INTERNAL_ERROR")
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ErrorResponse {
        private String error;
        private String code;
        private Map<String, String> details;
        private LocalDateTime timestamp;
    }
}
