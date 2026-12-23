package kz.travel.exception;

// Общее исключение приложения. Его текст показывается пользователю
public class TravelException extends Exception {
    public TravelException(String message) {
        super(message);
    }

    public TravelException(String message, Throwable cause) {
        super(message, cause);
    }
}
