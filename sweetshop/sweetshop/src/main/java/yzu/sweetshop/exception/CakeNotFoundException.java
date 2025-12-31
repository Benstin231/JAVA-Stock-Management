package yzu.sweetshop.exception;

public class CakeNotFoundException extends RuntimeException {
    public CakeNotFoundException(String message) {
        super(message);
    }

    public CakeNotFoundException(Long cakeId) {
        super("找不到蛋糕ID: " + cakeId);
    }
}
