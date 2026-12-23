package kz.travel.repository;

import kz.travel.exception.TravelException;
import kz.travel.model.Booking;

// Бронь нельзя просто изменить или удалить: её создают, оплачивают или отменяют
public interface BookingRepository extends ReadRepository<Booking> {
    void create(Booking booking) throws TravelException;

    void pay(int bookingId) throws TravelException;

    void cancel(int bookingId) throws TravelException;

    int countByClient(int clientId) throws TravelException;
}
