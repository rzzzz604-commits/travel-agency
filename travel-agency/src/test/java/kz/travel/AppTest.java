package kz.travel;

import kz.travel.database.DatabaseConnection;
import kz.travel.database.JdbcBookingRepository;
import kz.travel.database.JdbcClientRepository;
import kz.travel.database.JdbcManagerRepository;
import kz.travel.database.JdbcTourRepository;
import kz.travel.discount.GroupDiscount;
import kz.travel.discount.RegularClientDiscount;
import kz.travel.exception.NoPlacesException;
import kz.travel.exception.TravelException;
import kz.travel.factory.TourFactory;
import kz.travel.model.Booking;
import kz.travel.model.BookingStatus;
import kz.travel.model.Client;
import kz.travel.model.Manager;
import kz.travel.model.Tour;
import kz.travel.model.TourType;
import kz.travel.service.BookingService;
import kz.travel.service.ClientService;
import kz.travel.service.ReportService;
import kz.travel.service.TourService;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// Простая проверка на настоящей базе. Запускается как обычный main.
// Свои тестовые записи программа в конце удаляет.
public class AppTest {
    private static final String PHONE = "+77999999999";
    private static final String TITLE = "Тестовый тур";
    private static int passed = 0;
    private static int failed = 0;

    // Действие, которое может выбросить исключение
    private interface Action {
        void run() throws TravelException;
    }

    public static void main(String[] args) throws Exception {
        DatabaseConnection database = DatabaseConnection.getInstance();
        JdbcClientRepository clientRepository = new JdbcClientRepository(database);
        JdbcTourRepository tourRepository = new JdbcTourRepository(database);
        JdbcBookingRepository bookingRepository = new JdbcBookingRepository(database);
        ClientService clients = new ClientService(clientRepository);
        TourService tours = new TourService(tourRepository);
        BookingService bookings = new BookingService(bookingRepository, new JdbcManagerRepository(database),
                List.of(new GroupDiscount(), new RegularClientDiscount()));
        ReportService reports = new ReportService(clientRepository, tourRepository, bookingRepository);

        clean(database);
        try {
            Manager manager = bookings.getManagers().get(0);
            check("Подключение к базе", manager != null);

            clients.save(new Client(0, "Тест Тестов", PHONE, "test@example.com"));
            Client client = findClient(clients);
            check("Клиент: добавление и чтение", client != null);
            clients.save(new Client(client.getId(), "Тест Новый", PHONE, "test@example.com"));
            client = findClient(clients);
            check("Клиент: изменение", client.getFullName().equals("Тест Новый"));
            checkError("Повтор телефона не разрешён",
                    () -> clients.save(new Client(0, "Другой", PHONE, "a@example.com")));
            checkError("Неправильный телефон не разрешён",
                    () -> clients.save(new Client(0, "Другой", "123", "a@example.com")));

            LocalDate date = LocalDate.now().plusMonths(2);
            tours.save(TourFactory.create(TourType.MOUNTAIN, 0, TITLE, "Казахстан", date, 2, 30000, 10));
            Tour tour = findTour(tours);
            check("Тур: добавление и поиск", tour != null);
            tours.save(TourFactory.create(TourType.MOUNTAIN, tour.getId(), TITLE, "Казахстан", date, 3, 35000, 10));
            check("Тур: изменение", findTour(tours).getBasePrice() == 35000);
            tours.delete(tour.getId());
            check("Тур: удаление", findTour(tours) == null);

            tours.save(TourFactory.create(TourType.MOUNTAIN, 0, TITLE, "Казахстан", date, 2, 30000, 10));
            tour = findTour(tours);
            check("Горный тур: цена 30000 + 20000", tour.getPricePerPerson() == 50000);
            checkError("Тур с прошедшей датой не разрешён",
                    () -> tours.save(TourFactory.create(TourType.BEACH, 0, TITLE, "Турция",
                            LocalDate.now().minusDays(1), 2, 1000, 5)));

            Booking group = bookings.book(client, tour, manager, 5);
            check("Скидка группе 10%: 225000", group.getInvoice().getTotal() == 225000);
            check("Места уменьшились до 5", findTour(tours).getFreePlaces() == 5);
            checkNoPlaces(bookings, client, tour, manager);
            check("После ошибки мест всё ещё 5", findTour(tours).getFreePlaces() == 5);

            long revenueBefore = reports.createReport().getRevenue();
            int id = findBooking(bookings).getId();
            bookings.pay(id);
            check("Оплата брони", findBooking(bookings).getStatus() == BookingStatus.PAID);
            check("Выручка в отчёте выросла на 225000",
                    reports.createReport().getRevenue() == revenueBefore + 225000);
            checkError("Оплатить второй раз нельзя", () -> bookings.pay(id));
            int tourId = tour.getId();
            checkError("Тур с бронью нельзя удалить", () -> tours.delete(tourId));
            bookings.cancel(id);
            check("Отмена вернула места: 10", findTour(tours).getFreePlaces() == 10);
            checkError("Отменить второй раз нельзя", () -> bookings.cancel(id));

            check("20 потоков на 10 мест: продано ровно 10",
                    bookInThreads(bookings, client, tour, manager) == 10);
            check("Осталось 0 мест", findTour(tours).getFreePlaces() == 0);
        } finally {
            clean(database);
        }
        clients.save(new Client(0, "Тест Тестов", PHONE, "test@example.com"));
        clients.delete(findClient(clients).getId());
        check("Клиент: удаление", findClient(clients) == null);

        System.out.println("\nПройдено: " + passed + ", не пройдено: " + failed);
    }

    // 20 потоков одновременно бронируют по одному месту
    private static int bookInThreads(BookingService bookings, Client client, Tour tour, Manager manager)
            throws InterruptedException {
        AtomicInteger success = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Thread thread = new Thread(() -> {
                try {
                    bookings.book(client, tour, manager, 1);
                    success.incrementAndGet();
                } catch (NoPlacesException e) {
                    // так и должно быть: десяти потокам мест не хватит
                } catch (TravelException e) {
                    System.out.println(e.getMessage());
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return success.get();
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "[OK]     " : "[ОШИБКА] ") + name);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    // Проверка проходит, если действие выбросило TravelException
    private static void checkError(String name, Action action) {
        try {
            action.run();
            check(name, false);
        } catch (TravelException e) {
            check(name + " -> " + e.getMessage(), true);
        }
    }

    private static void checkNoPlaces(BookingService bookings, Client client, Tour tour, Manager manager)
            throws TravelException {
        try {
            bookings.book(client, tour, manager, 6);
            check("Мест не хватает", false);
        } catch (NoPlacesException e) {
            check("6 человек на 5 мест -> " + e.getMessage(), true);
        }
    }

    private static Client findClient(ClientService clients) throws TravelException {
        for (Client client : clients.getAll()) {
            if (client.getPhone().equals(PHONE)) {
                return client;
            }
        }
        return null;
    }

    private static Tour findTour(TourService tours) throws TravelException {
        List<Tour> found = tours.search(TITLE);
        return found.isEmpty() ? null : found.get(0);
    }

    private static Booking findBooking(BookingService bookings) throws TravelException {
        for (Booking booking : bookings.getAll()) {
            if (booking.getClient().getPhone().equals(PHONE)) {
                return booking;
            }
        }
        return null;
    }

    private static void clean(DatabaseConnection database) throws Exception {
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM bookings WHERE client_id IN "
                    + "(SELECT id FROM clients WHERE phone = '" + PHONE + "')");
            statement.executeUpdate("DELETE FROM clients WHERE phone = '" + PHONE + "'");
            statement.executeUpdate("DELETE FROM tours WHERE title = '" + TITLE + "'");
        }
    }
}
