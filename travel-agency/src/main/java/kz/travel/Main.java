package kz.travel;

import kz.travel.database.DatabaseConnection;
import kz.travel.database.JdbcBookingRepository;
import kz.travel.database.JdbcClientRepository;
import kz.travel.database.JdbcManagerRepository;
import kz.travel.database.JdbcTourRepository;
import kz.travel.discount.GroupDiscount;
import kz.travel.discount.RegularClientDiscount;
import kz.travel.exception.TravelException;
import kz.travel.service.BookingService;
import kz.travel.service.ClientService;
import kz.travel.service.ReportService;
import kz.travel.service.TourService;
import kz.travel.ui.BookingPanel;
import kz.travel.ui.ClientPanel;
import kz.travel.ui.MainFrame;
import kz.travel.ui.ReportPanel;
import kz.travel.ui.TourPanel;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    // Русские надписи в стандартных окон
    private static void setRussianButtons() {
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.messageDialogTitle", "Сообщение");
    }

    // Здесь собираются все части: база -> репозитории -> сервисы -> окно
    private static void start() {
        setRussianButtons();
        try {
            DatabaseConnection database = DatabaseConnection.getInstance();
            JdbcClientRepository clients = new JdbcClientRepository(database);
            JdbcTourRepository tours = new JdbcTourRepository(database);
            JdbcManagerRepository managers = new JdbcManagerRepository(database);
            JdbcBookingRepository bookings = new JdbcBookingRepository(database);

            ClientService clientService = new ClientService(clients);
            TourService tourService = new TourService(tours);
            BookingService bookingService = new BookingService(bookings, managers,
                    List.of(new GroupDiscount(), new RegularClientDiscount()));
            ReportService reportService = new ReportService(clients, tours, bookings);

            MainFrame frame = new MainFrame(
                    new TourPanel(tourService),
                    new ClientPanel(clientService),
                    new BookingPanel(bookingService, clientService, tourService),
                    new ReportPanel(reportService));
            frame.setVisible(true);
        } catch (TravelException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
