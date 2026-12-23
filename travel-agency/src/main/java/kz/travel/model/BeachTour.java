package kz.travel.model;

import java.time.LocalDate;

public class BeachTour extends Tour {
    private static final long INSURANCE_PRICE = 10000;

    public BeachTour(int id, String title, String country, LocalDate startDate,
                     int days, long basePrice, int freePlaces) {
        super(id, title, country, startDate, days, basePrice, freePlaces);
    }

    @Override
    public TourType getType() {
        return TourType.BEACH;
    }

    @Override
    public long getExtraPrice() {
        return INSURANCE_PRICE;
    }

    @Override
    public String getExtraName() {
        return "страховка";
    }
}
