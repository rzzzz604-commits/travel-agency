package kz.travel.factory;

import kz.travel.model.BeachTour;
import kz.travel.model.ExcursionTour;
import kz.travel.model.MountainTour;
import kz.travel.model.Tour;
import kz.travel.model.TourType;

import java.time.LocalDate;

// Паттерн Factory: создание нужного вида тура собрано в одном месте
public class TourFactory {
    public static Tour create(TourType type, int id, String title, String country,
                              LocalDate startDate, int days, long basePrice, int freePlaces) {
        return switch (type) {
            case BEACH -> new BeachTour(id, title, country, startDate, days, basePrice, freePlaces);
            case EXCURSION -> new ExcursionTour(id, title, country, startDate, days, basePrice, freePlaces);
            case MOUNTAIN -> new MountainTour(id, title, country, startDate, days, basePrice, freePlaces);
        };
    }
}
