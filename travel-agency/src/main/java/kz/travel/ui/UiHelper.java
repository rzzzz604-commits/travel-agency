package kz.travel.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

// Общие цвета и элементы, чтобы все вкладки выглядели одинаково
public class UiHelper {
    public static final Color MAIN_COLOR = new Color(0, 105, 120);
    public static final Font FONT = new Font("SansSerif", Font.PLAIN, 14);

    public static JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(FONT);
        button.setBackground(MAIN_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.addActionListener(event -> action.run());
        return button;
    }

    public static DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(220, 228, 230));
        table.setSelectionBackground(new Color(190, 225, 230));
        table.getTableHeader().setFont(FONT.deriveFont(Font.BOLD));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        return table;
    }

    // Форма: слева подписи, справа поля
    public static JPanel createForm(String[] labels, JComponent[] fields) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setFont(FONT);
            fields[i].setFont(FONT);
            form.add(label);
            form.add(fields[i]);
        }
        return form;
    }

    public static String money(long value) {
        return String.format("%,d тг", value).replace(',', ' ');
    }
}
