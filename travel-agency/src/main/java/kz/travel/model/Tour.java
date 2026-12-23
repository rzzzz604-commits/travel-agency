package kz.travel.model;

import java.time.LocalDate;

// Абстрактный тур. Просто "тура" не бывает, бывает пляжный, экскурсионный или горный
public abstract class Tour {
    private final int id;
    private final String title;
    private final String country;
    private final LocalDate startDate;
    private final int days;
    private final long basePrice;
    private final int freePlaces;

    public Tour(int id, String title, String country, LocalDate startDate,
                int days, long basePrice, int freePlaces) {
        this.id = id;
        this.title = title;
        this.country = country;
        this.startDate = startDate;
        this.days = days;
        this.basePrice = basePrice;
        this.freePlaces = freePlaces;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCountry() {
        return country;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public int getDays() {
        return days;
    }

    public long getBasePrice() {
        return basePrice;
    }

    public int getFreePlaces() {
        return freePlaces;
    }

    public abstract TourType getType();

    // Обязательная доплата: у каждого вида тура своя
    public abstract long getExtraPrice();

    public abstract String getExtraName();

    // Полиморфизм: метод один, а результат зависит от вида тура
    public long getPricePerPerson() {
        return basePrice + getExtraPrice();
    }

    @Override
    public String toString() {
        return title + " (" + country + ", мест: " + freePlaces + ")";
    }
}
