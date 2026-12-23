package kz.travel.model;

import java.time.LocalDate;

public class ExcursionTour extends Tour {
    private static final long GUIDE_PRICE = 15000;

    public ExcursionTour(int id, String title, String country, LocalDate startDate,
                         int days, long basePrice, int freePlaces) {
        super(id, title, country, startDate, days, basePrice, freePlaces);
    }

    @Override
    public TourType getType() {
        return TourType.EXCURSION;
    }

    @Override
    public long getExtraPrice() {
        return GUIDE_PRICE;
    }

    @Override
    public String getExtraName() {
        return "услуги гида";
    }
}
