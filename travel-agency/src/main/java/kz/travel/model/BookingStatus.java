package kz.travel.model;

public enum BookingStatus {
    NEW("Новая"),
    PAID("Оплачена"),
    CANCELLED("Отменена");

    private final String title;

    BookingStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
