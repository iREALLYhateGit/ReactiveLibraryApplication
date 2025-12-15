package ui;

import service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EventLogPanel extends JPanel {
    private JTable eventTable;
    private DefaultTableModel tableModel;
    private JLabel eventCountLabel;
    private int eventCount = 0;

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public EventLogPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Таблица событий
        add(createTablePanel(), BorderLayout.CENTER);

        // Нижняя панель
        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Лог системных событий"));

        JLabel descLabel = new JLabel(
                "📋 Все события в системе в реальном времени");
        descLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(descLabel);

        panel.add(Box.createHorizontalStrut(20));

        JButton clearButton = new JButton("🗑️ Очистить лог");
        clearButton.addActionListener(e -> clearLog());
        panel.add(clearButton);

        JButton exportButton = new JButton("💾 Экспорт");
        exportButton.addActionListener(e -> exportLog());
        panel.add(exportButton);

        return panel;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"Время", "Тип события", "Сообщение", "Детали"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        eventTable = new JTable(tableModel);
        eventTable.setRowHeight(25);
        eventTable.getTableHeader().setReorderingAllowed(false);

        // Настройка ширины колонок
        eventTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        eventTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        eventTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        eventTable.getColumnModel().getColumn(3).setPreferredWidth(150);

        return new JScrollPane(eventTable);
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        eventCountLabel = new JLabel("Всего событий: 0");
        eventCountLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(eventCountLabel);

        return panel;
    }

    public void addEvent(LibraryService.LibraryEvent event) {
        String time = LocalDateTime.now().format(TIME_FORMATTER);
        String type = formatEventType(event.type);
        String details = event.data != null ? event.data.toString() : "-";

        tableModel.insertRow(0, new Object[]{
                time,
                type,
                event.message,
                details
        });

        eventCount++;
        eventCountLabel.setText("Всего событий: " + eventCount);

        // Ограничиваем количество строк
        if (tableModel.getRowCount() > 1000) {
            tableModel.removeRow(tableModel.getRowCount() - 1);
        }

        // Применяем цвет в зависимости от типа
        // (В реальном приложении можно использовать custom renderer)
    }

    private String formatEventType(LibraryService.LibraryEvent.Type type) {
        return switch (type) {
            case BOOK_ADDED -> "📚 Книга добавлена";
            case BOOK_STATUS_CHANGED -> "🔄 Статус изменен";
            case STATS_UPDATED -> "📊 Статистика";
            case BOOK_BORROWED -> null;
            case BOOK_RETURNED -> null;
            case BOOK_RESERVED -> null;
        };
    }

    private void clearLog() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Очистить весь лог событий?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.setRowCount(0);
            eventCount = 0;
            eventCountLabel.setText("Всего событий: 0");
        }
    }

    private void exportLog() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Лог пуст. Нечего экспортировать.",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранить лог событий");
        fileChooser.setSelectedFile(new File("event_log_" +
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".txt"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(file))) {

                writer.write("=".repeat(80) + "\n");
                writer.write("ЛОГ СОБЫТИЙ БИБЛИОТЕКИ\n");
                writer.write("Экспорт: " + LocalDateTime.now() + "\n");
                writer.write("Всего событий: " + tableModel.getRowCount() + "\n");
                writer.write("=".repeat(80) + "\n\n");

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    writer.write(String.format("[%s] %s: %s (Детали: %s)\n",
                            tableModel.getValueAt(i, 0), // Время
                            tableModel.getValueAt(i, 1), // Тип
                            tableModel.getValueAt(i, 2), // Сообщение
                            tableModel.getValueAt(i, 3)  // Детали
                    ));
                }

                JOptionPane.showMessageDialog(this,
                        "Лог успешно экспортирован в:\n" + file.getAbsolutePath(),
                        "Экспорт завершен", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка экспорта: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

}
