package kz.travel.ui;

import kz.travel.model.Client;
import kz.travel.service.ClientService;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class ClientPanel extends JPanel implements Refreshable {
    private final ClientService service;
    private final DefaultTableModel model = UiHelper.createModel("№", "ФИО", "Телефон", "Email");
    private final JTable table = UiHelper.createTable(model);
    private List<Client> clients = new ArrayList<>();

    public ClientPanel(ClientService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(UiHelper.createButton("Добавить", () -> openForm(null)));
        buttons.add(UiHelper.createButton("Изменить", this::editSelected));
        buttons.add(UiHelper.createButton("Удалить", this::deleteSelected));
        buttons.add(UiHelper.createButton("Обновить", this::refresh));

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        new BackgroundTask<>(this, service::getAll, this::showClients).execute();
    }

    private void showClients(List<Client> list) {
        clients = list;
        model.setRowCount(0);
        for (Client client : clients) {
            model.addRow(new Object[]{client.getId(), client.getFullName(),
                    client.getPhone(), client.getEmail()});
        }
    }

    private Client getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите клиента в таблице");
            return null;
        }
        return clients.get(row);
    }

    private void editSelected() {
        Client client = getSelected();
        if (client != null) {
            openForm(client);
        }
    }

    // Одна форма и для добавления (client == null), и для изменения
    private void openForm(Client client) {
        JTextField name = new JTextField(client == null ? "" : client.getFullName(), 20);
        JTextField phone = new JTextField(client == null ? "+7" : client.getPhone());
        JTextField email = new JTextField(client == null ? "" : client.getEmail());
        JPanel form = UiHelper.createForm(
                new String[]{"ФИО", "Телефон", "Email"},
                new JComponent[]{name, phone, email});

        int answer = JOptionPane.showConfirmDialog(this, form, "Клиент",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.OK_OPTION) {
            int id = client == null ? 0 : client.getId();
            Client newClient = new Client(id, name.getText().trim(),
                    phone.getText().trim(), email.getText().trim());
            new BackgroundTask<>(this, () -> {
                service.save(newClient);
                return null;
            }, result -> refresh()).execute();
        }
    }

    private void deleteSelected() {
        Client client = getSelected();
        if (client == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить клиента " + client.getFullName() + "?",
                "Удаление", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            new BackgroundTask<>(this, () -> {
                service.delete(client.getId());
                return null;
            }, result -> refresh()).execute();
        }
    }
}
