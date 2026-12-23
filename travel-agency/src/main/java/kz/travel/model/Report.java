package kz.travel.model;

import java.util.List;
import java.util.Map;

// Готовый отчёт. Агрегация: список туров передаётся снаружи и живёт отдельно от отчёта
public class Report {
    private final int clientsCount;
    private final long revenue;
    private final Map<BookingStatus, Integer> bookingsByStatus;
    private final Map<String, Integer> peopleByTour;
    private final List<Tour> toursWithPlaces;

    public Report(int clientsCount, long revenue, Map<BookingStatus, Integer> bookingsByStatus,
                  Map<String, Integer> peopleByTour, List<Tour> toursWithPlaces) {
        this.clientsCount = clientsCount;
        this.revenue = revenue;
        this.bookingsByStatus = bookingsByStatus;
        this.peopleByTour = peopleByTour;
        this.toursWithPlaces = toursWithPlaces;
    }

    public long getRevenue() {
        return revenue;
    }

    public String toText() {
        StringBuilder text = new StringBuilder();
        text.append("ОТЧЁТ ТУРИСТИЧЕСКОГО АГЕНТСТВА\n\n");
        text.append("Всего клиентов: ").append(clientsCount).append("\n");
        text.append("Выручка (оплаченные брони): ").append(String.format("%,d", revenue).replace(',', ' ')).append(" тг\n\n");

        text.append("Бронирования по статусам:\n");
        for (BookingStatus status : bookingsByStatus.keySet()) {
            text.append("  ").append(status).append(": ").append(bookingsByStatus.get(status)).append("\n");
        }

        text.append("\nСколько человек едет в каждый тур:\n");
        for (String title : peopleByTour.keySet()) {
            text.append("  ").append(title).append(": ").append(peopleByTour.get(title)).append("\n");
        }

        text.append("\nТуры, где есть свободные места:\n");
        for (Tour tour : toursWithPlaces) {
            text.append("  ").append(tour.getTitle()).append(": ").append(tour.getFreePlaces()).append("\n");
        }
        return text.toString();
    }
}
