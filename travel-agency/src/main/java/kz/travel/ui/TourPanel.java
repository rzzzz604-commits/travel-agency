package kz.travel.ui;

import kz.travel.factory.TourFactory;
import kz.travel.model.Tour;
import kz.travel.model.TourType;
import kz.travel.service.TourService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TourPanel extends JPanel implements Refreshable {
    private final TourService service;
    private final JTextField searchField = new JTextField(15);
    private final DefaultTableModel model = UiHelper.createModel(
            "№", "Название", "Страна", "Вид", "Начало", "Дней", "Цена за человека", "Включено", "Мест");
    private final JTable table = UiHelper.createTable(model);
    private List<Tour> tours = new ArrayList<>();

    public TourPanel(TourService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(45);
        table.getColumnModel().getColumn(6).setPreferredWidth(130);
        table.getColumnModel().getColumn(7).setPreferredWidth(140);
        table.getColumnModel().getColumn(8).setPreferredWidth(45);

        searchField.setFont(UiHelper.FONT);
        searchField.addActionListener(event -> refresh());
        JLabel searchLabel = new JLabel("     Поиск:");
        searchLabel.setFont(UiHelper.FONT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(UiHelper.createButton("Добавить", () -> openForm(null)));
        buttons.add(UiHelper.createButton("Изменить", this::editSelected));
        buttons.add(UiHelper.createButton("Удалить", this::deleteSelected));
        buttons.add(searchLabel);
        buttons.add(searchField);
        buttons.add(UiHelper.createButton("Найти", this::refresh));

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // Если поле поиска пустое, search вернёт все туры
    @Override
    public void refresh() {
        String text = searchField.getText();
        new BackgroundTask<>(this, () -> service.search(text), this::showTours).execute();
    }

    private void showTours(List<Tour> list) {
        tours = list;
        model.setRowCount(0);
        for (Tour tour : tours) {
            model.addRow(new Object[]{tour.getId(), tour.getTitle(), tour.getCountry(), tour.getType(),
                    tour.getStartDate(), tour.getDays(), UiHelper.money(tour.getPricePerPerson()),
                    tour.getExtraName(), tour.getFreePlaces()});
        }
    }

    private Tour getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите тур в таблице");
            return null;
        }
        return tours.get(row);
    }

    private void editSelected() {
        Tour tour = getSelected();
        if (tour != null) {
            openForm(tour);
        }
    }

    private void openForm(Tour tour) {
        JTextField title = new JTextField(tour == null ? "" : tour.getTitle(), 20);
        JTextField country = new JTextField(tour == null ? "" : tour.getCountry());
        JComboBox<TourType> type = new JComboBox<>(TourType.values());
        JTextField date = new JTextField(tour == null ? "" : tour.getStartDate().toString());
        JTextField days = new JTextField(tour == null ? "" : String.valueOf(tour.getDays()));
        JTextField price = new JTextField(tour == null ? "" : String.valueOf(tour.getBasePrice()));
        JTextField places = new JTextField(tour == null ? "" : String.valueOf(tour.getFreePlaces()));
        if (tour != null) {
            type.setSelectedItem(tour.getType());
        }
        JPanel form = UiHelper.createForm(
                new String[]{"Название", "Страна", "Вид тура", "Дата (гггг-мм-дд)",
                        "Количество дней", "Цена без доплаты, тг", "Свободных мест"},
                new JComponent[]{title, country, type, date, days, price, places});

        int answer = JOptionPane.showConfirmDialog(this, form, "Тур",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Tour newTour = TourFactory.create(
                    (TourType) type.getSelectedItem(),
                    tour == null ? 0 : tour.getId(),
                    title.getText().trim(),
                    country.getText().trim(),
                    LocalDate.parse(date.getText().trim()),
                    Integer.parseInt(days.getText().trim()),
                    Long.parseLong(price.getText().trim()),
                    Integer.parseInt(places.getText().trim()));
            new BackgroundTask<>(this, () -> {
                service.save(newTour);
                return null;
            }, result -> refresh()).execute();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Дни, цена и места должны быть целыми числами",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Дата должна быть в виде 2027-06-15",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        Tour tour = getSelected();
        if (tour == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить тур " + tour.getTitle() + "?",
                "Удаление", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            new BackgroundTask<>(this, () -> {
                service.delete(tour.getId());
                return null;
            }, result -> refresh()).execute();
        }
    }
}
