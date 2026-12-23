package kz.travel.service;

import kz.travel.exception.TravelException;
import kz.travel.model.Booking;
import kz.travel.model.BookingStatus;
import kz.travel.model.Client;
import kz.travel.model.Report;
import kz.travel.model.Tour;
import kz.travel.repository.ReadRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ReportService {
    private final ReadRepository<Client> clientRepository;
    private final ReadRepository<Tour> tourRepository;
    private final ReadRepository<Booking> bookingRepository;

    public ReportService(ReadRepository<Client> clientRepository,
                         ReadRepository<Tour> tourRepository,
                         ReadRepository<Booking> bookingRepository) {
        this.clientRepository = clientRepository;
        this.tourRepository = tourRepository;
        this.bookingRepository = bookingRepository;
    }

    // Три запроса к базе выполняются параллельно в трёх потоках
    public Report createReport() throws TravelException {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            Future<List<Client>> clients = executor.submit(() -> clientRepository.findAll());
            Future<List<Tour>> tours = executor.submit(() -> tourRepository.findAll());
            Future<List<Booking>> bookings = executor.submit(() -> bookingRepository.findAll());

            // get() ждёт, пока поток закончит работу
            return calculate(clients.get(), tours.get(), bookings.get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TravelException("Создание отчёта прервано", e);
        } catch (ExecutionException e) {
            throw new TravelException("Не удалось создать отчёт: " + e.getCause().getMessage(), e);
        } finally {
            executor.shutdown();
        }
    }

    private Report calculate(List<Client> clients, List<Tour> tours, List<Booking> bookings) {
        long revenue = 0;
        Map<BookingStatus, Integer> byStatus = new TreeMap<>();
        Map<String, Integer> peopleByTour = new HashMap<>();

        for (Booking booking : bookings) {
            byStatus.merge(booking.getStatus(), 1, Integer::sum);
            if (booking.getStatus() == BookingStatus.PAID) {
                revenue += booking.getInvoice().getTotal();
            }
            if (booking.getStatus() != BookingStatus.CANCELLED) {
                peopleByTour.merge(booking.getTour().getTitle(), booking.getPeopleCount(), Integer::sum);
            }
        }

        List<Tour> withPlaces = new ArrayList<>();
        for (Tour tour : tours) {
            if (tour.getFreePlaces() > 0) {
                withPlaces.add(tour);
            }
        }
        return new Report(clients.size(), revenue, byStatus, peopleByTour, withPlaces);
    }
}
