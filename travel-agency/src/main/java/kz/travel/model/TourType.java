package kz.travel.model;

public enum TourType {
    BEACH("Пляжный"),
    EXCURSION("Экскурсионный"),
    MOUNTAIN("Горный");

    private final String title;

    TourType(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
