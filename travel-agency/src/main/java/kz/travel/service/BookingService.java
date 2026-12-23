package kz.travel.service;

import kz.travel.discount.Discount;
import kz.travel.exception.TravelException;
import kz.travel.model.Booking;
import kz.travel.model.BookingStatus;
import kz.travel.model.Client;
import kz.travel.model.Manager;
import kz.travel.model.Tour;
import kz.travel.repository.BookingRepository;
import kz.travel.repository.ReadRepository;

import java.time.LocalDate;
import java.util.List;

public class BookingService {
    private final BookingRepository bookingRepository;
    private final ReadRepository<Manager> managerRepository;
    private final List<Discount> discounts;

    public BookingService(BookingRepository bookingRepository,
                          ReadRepository<Manager> managerRepository,
                          List<Discount> discounts) {
        this.bookingRepository = bookingRepository;
        this.managerRepository = managerRepository;
        this.discounts = discounts;
    }

    public List<Booking> getAll() throws TravelException {
        return bookingRepository.findAll();
    }

    public List<Manager> getManagers() throws TravelException {
        return managerRepository.findAll();
    }

    public Booking book(Client client, Tour tour, Manager manager, int peopleCount) throws TravelException {
        if (client == null || tour == null || manager == null) {
            throw new TravelException("Выберите клиента, тур и менеджера");
        }
        if (peopleCount <= 0) {
            throw new TravelException("Количество человек должно быть больше нуля");
        }
        if (tour.getStartDate().isBefore(LocalDate.now())) {
            throw new TravelException("Этот тур уже начался");
        }
        int discount = findBestDiscount(peopleCount, bookingRepository.countByClient(client.getId()));
        Booking booking = new Booking(0, client, tour, manager, peopleCount,
                tour.getPricePerPerson(), discount, BookingStatus.NEW, LocalDate.now());
        bookingRepository.create(booking);
        return booking;
    }

    public void pay(int bookingId) throws TravelException {
        bookingRepository.pay(bookingId);
    }

    public void cancel(int bookingId) throws TravelException {
        bookingRepository.cancel(bookingId);
    }

    // Скидки не складываются, берётся самая большая
    private int findBestDiscount(int peopleCount, int clientBookings) {
        int best = 0;
        for (Discount discount : discounts) {
            best = Math.max(best, discount.getPercent(peopleCount, clientBookings));
        }
        return best;
    }
}
