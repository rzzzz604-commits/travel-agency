package kz.travel.model;

import java.time.LocalDate;

public class MountainTour extends Tour {
    private static final long EQUIPMENT_PRICE = 20000;

    public MountainTour(int id, String title, String country, LocalDate startDate,
                        int days, long basePrice, int freePlaces) {
        super(id, title, country, startDate, days, basePrice, freePlaces);
    }

    @Override
    public TourType getType() {
        return TourType.MOUNTAIN;
    }

    @Override
    public long getExtraPrice() {
        return EQUIPMENT_PRICE;
    }

    @Override
    public String getExtraName() {
        return "аренда снаряжения";
    }
}
