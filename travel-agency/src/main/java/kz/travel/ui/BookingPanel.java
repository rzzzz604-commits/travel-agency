package kz.travel.ui;

import kz.travel.exception.TravelException;
import kz.travel.model.Booking;
import kz.travel.model.Client;
import kz.travel.model.Manager;
import kz.travel.model.Tour;
import kz.travel.service.BookingService;
import kz.travel.service.ClientService;
import kz.travel.service.TourService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class BookingPanel extends JPanel implements Refreshable {
    private final BookingService bookingService;
    private final ClientService clientService;
    private final TourService tourService;
    private final DefaultTableModel model = UiHelper.createModel(
            "№", "Клиент", "Тур", "Менеджер", "Человек", "Скидка", "Итого", "Статус", "Дата");
    private final JTable table = UiHelper.createTable(model);
    private List<Booking> bookings = new ArrayList<>();

    public BookingPanel(BookingService bookingService, ClientService clientService, TourService tourService) {
        this.bookingService = bookingService;
        this.clientService = clientService;
        this.tourService = tourService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(UiHelper.createButton("Новая бронь", this::prepareForm));
        buttons.add(UiHelper.createButton("Оплатить", this::paySelected));
        buttons.add(UiHelper.createButton("Отменить бронь", this::cancelSelected));
        buttons.add(UiHelper.createButton("Обновить", this::refresh));

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        new BackgroundTask<>(this, bookingService::getAll, this::showBookings).execute();
    }

    private void showBookings(List<Booking> list) {
        bookings = list;
        model.setRowCount(0);
        for (Booking booking : bookings) {
            model.addRow(new Object[]{booking.getId(), booking.getClient().getFullName(),
                    booking.getTour().getTitle(), booking.getManager().getFullName(),
                    booking.getPeopleCount(), booking.getInvoice().getDiscountPercent() + "%",
                    UiHelper.money(booking.getInvoice().getTotal()),
                    booking.getStatus(), booking.getBookingDate()});
        }
    }

    // Данные для выпадающих списков, загруженные из базы
    private record FormData(List<Client> clients, List<Tour> tours, List<Manager> managers) {
    }

    private FormData loadFormData() throws TravelException {
        return new FormData(clientService.getAll(), tourService.getAll(), bookingService.getManagers());
    }

    private void prepareForm() {
        new BackgroundTask<>(this, this::loadFormData, this::openForm).execute();
    }

    private void openForm(FormData data) {
        JComboBox<Client> client = new JComboBox<>(data.clients().toArray(new Client[0]));
        JComboBox<Tour> tour = new JComboBox<>(data.tours().toArray(new Tour[0]));
        JComboBox<Manager> manager = new JComboBox<>(data.managers().toArray(new Manager[0]));
        JSpinner people = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        JPanel form = UiHelper.createForm(
                new String[]{"Клиент", "Тур", "Менеджер", "Количество человек"},
                new JComponent[]{client, tour, manager, people});

        int answer = JOptionPane.showConfirmDialog(this, form, "Новая бронь",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.OK_OPTION) {
            Client selectedClient = (Client) client.getSelectedItem();
            Tour selectedTour = (Tour) tour.getSelectedItem();
            Manager selectedManager = (Manager) manager.getSelectedItem();
            int count = (Integer) people.getValue();
            new BackgroundTask<>(this,
                    () -> bookingService.book(selectedClient, selectedTour, selectedManager, count),
                    this::showResult).execute();
        }
    }

    private void showResult(Booking booking) {
        refresh();
        JOptionPane.showMessageDialog(this, "Бронь создана.\nСкидка: "
                + booking.getInvoice().getDiscountPercent() + "%\nК оплате: "
                + UiHelper.money(booking.getInvoice().getTotal()));
    }

    private Booking getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите бронь в таблице");
            return null;
        }
        return bookings.get(row);
    }

    private void paySelected() {
        Booking booking = getSelected();
        if (booking != null) {
            new BackgroundTask<>(this, () -> {
                bookingService.pay(booking.getId());
                return null;
            }, result -> refresh()).execute();
        }
    }

    private void cancelSelected() {
        Booking booking = getSelected();
        if (booking == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Отменить бронь № " + booking.getId() + "?",
                "Отмена брони", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            new BackgroundTask<>(this, () -> {
                bookingService.cancel(booking.getId());
                return null;
            }, result -> refresh()).execute();
        }
    }
}
