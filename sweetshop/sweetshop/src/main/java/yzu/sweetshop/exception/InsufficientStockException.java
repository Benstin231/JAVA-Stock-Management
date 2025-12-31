package yzu.sweetshop.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(Long productId, Integer required, Integer available) {
        super(String.format("商品ID %d 庫存不足。需要: %d, 可用: %d", productId, required, available));
    }
}
