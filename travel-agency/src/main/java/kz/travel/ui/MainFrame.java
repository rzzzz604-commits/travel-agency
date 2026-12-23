package kz.travel.ui;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class MainFrame extends JFrame {
    public MainFrame(TourPanel tours, ClientPanel clients, BookingPanel bookings, ReportPanel report) {
        setTitle("Туристическое агентство");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Система управления туристическим агентством");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JPanel header = new JPanel();
        header.setBackground(UiHelper.MAIN_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        header.add(title);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiHelper.FONT);
        tabs.addTab("Туры", tours);
        tabs.addTab("Клиенты", clients);
        tabs.addTab("Бронирования", bookings);
        tabs.addTab("Отчёт", report);
        // При переходе на вкладку данные загружаются заново
        tabs.addChangeListener(event -> ((Refreshable) tabs.getSelectedComponent()).refresh());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        tours.refresh();
    }
}
