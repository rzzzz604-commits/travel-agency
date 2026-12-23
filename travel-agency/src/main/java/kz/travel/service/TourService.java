package kz.travel.service;

import kz.travel.exception.TravelException;
import kz.travel.model.Tour;
import kz.travel.repository.CrudRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TourService {
    private final CrudRepository<Tour> repository;

    public TourService(CrudRepository<Tour> repository) {
        this.repository = repository;
    }

    public List<Tour> getAll() throws TravelException {
        return repository.findAll();
    }

    // Поиск по названию или стране
    public List<Tour> search(String text) throws TravelException {
        String query = text.trim().toLowerCase();
        List<Tour> found = new ArrayList<>();
        for (Tour tour : repository.findAll()) {
            if (tour.getTitle().toLowerCase().contains(query)
                    || tour.getCountry().toLowerCase().contains(query)) {
                found.add(tour);
            }
        }
        return found;
    }

    public void save(Tour tour) throws TravelException {
        check(tour);
        if (tour.getId() == 0) {
            if (tour.getStartDate().isBefore(LocalDate.now())) {
                throw new TravelException("Дата начала тура уже прошла");
            }
            repository.add(tour);
        } else {
            repository.update(tour);
        }
    }

    public void delete(int id) throws TravelException {
        repository.delete(id);
    }

    private void check(Tour tour) throws TravelException {
        if (tour.getTitle().isBlank() || tour.getCountry().isBlank()) {
            throw new TravelException("Введите название и страну");
        }
        if (tour.getDays() <= 0 || tour.getBasePrice() <= 0) {
            throw new TravelException("Дни и цена должны быть больше нуля");
        }
        if (tour.getFreePlaces() < 0) {
            throw new TravelException("Количество мест не может быть отрицательным");
        }
    }
}
