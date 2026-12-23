package kz.travel.ui;

import kz.travel.model.Report;
import kz.travel.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportPanel extends JPanel implements Refreshable {
    private final ReportService service;
    private final JTextArea area = new JTextArea();

    public ReportPanel(ReportService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        area.setFont(UiHelper.FONT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(UiHelper.createButton("Сформировать отчёт", this::refresh));
        buttons.add(UiHelper.createButton("Сохранить в файл", this::saveToFile));

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        area.setText("Отчёт формируется...");
        new BackgroundTask<>(this, service::createReport, this::showReport).execute();
    }

    private void showReport(Report report) {
        area.setText(report.toText());
        area.setCaretPosition(0);
    }

    private void saveToFile() {
        String text = area.getText();
        Path file = Path.of("otchet.txt");
        new BackgroundTask<>(this, () -> Files.writeString(file, text),
                saved -> JOptionPane.showMessageDialog(this,
                        "Сохранено: " + saved.toAbsolutePath())).execute();
    }
}
