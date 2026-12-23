package kz.travel.exception;

public class NoPlacesException extends TravelException {
    public NoPlacesException() {
        super("В туре не хватает свободных мест");
    }
}
