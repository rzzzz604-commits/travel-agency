package kz.travel.model;

import java.time.LocalDate;

public class Booking {
    private final int id;
    // Ассоциация: бронирование знает клиента, тур и менеджера
    private final Client client;
    private final Tour tour;
    private final Manager manager;
    private final int peopleCount;
    private final BookingStatus status;
    private final LocalDate bookingDate;
    // Композиция: счёт создаётся в конструкторе бронирования
    private final Invoice invoice;

    public Booking(int id, Client client, Tour tour, Manager manager, int peopleCount,
                   long pricePerPerson, int discountPercent,
                   BookingStatus status, LocalDate bookingDate) {
        this.id = id;
        this.client = client;
        this.tour = tour;
        this.manager = manager;
        this.peopleCount = peopleCount;
        this.status = status;
        this.bookingDate = bookingDate;
        this.invoice = new Invoice(pricePerPerson, peopleCount, discountPercent);
    }

    public int getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public Tour getTour() {
        return tour;
    }

    public Manager getManager() {
        return manager;
    }

    public int getPeopleCount() {
        return peopleCount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public Invoice getInvoice() {
        return invoice;
    }
}
