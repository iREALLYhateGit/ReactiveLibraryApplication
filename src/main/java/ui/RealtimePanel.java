package ui;

import io.reactivex.rxjava3.disposables.CompositeDisposable;
import service.LibraryService;
import util.SwingScheduler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RealtimePanel extends JPanel {
    private final LibraryService libraryService;
    private final CompositeDisposable disposables;

    private JTable statusChangeTable;
    private DefaultTableModel tableModel;
    private JButton startButton;
    private JButton stopButton;
    private JLabel statusLabel;
    private JLabel updateCountLabel;
    private int updateCount = 0;

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public RealtimePanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.disposables = new CompositeDisposable();

        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель
        add(createControlPanel(), BorderLayout.NORTH);

        // Таблица изменений
        add(createTablePanel(), BorderLayout.CENTER);

        // Информационная панель
        add(createInfoPanel(), BorderLayout.SOUTH);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Управление мониторингом"));

        JLabel descLabel = new JLabel(
                "📡 Демонстрация real-time обновлений статусов книг каждые 2 секунды");
        descLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(descLabel);

        panel.add(Box.createHorizontalStrut(20));

        startButton = new JButton("▶️ Начать мониторинг");
        startButton.addActionListener(e -> startMonitoring());
        panel.add(startButton);

        stopButton = new JButton("⏸️ Остановить");
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopMonitoring());
        panel.add(stopButton);

        JButton clearButton = new JButton("🗑️ Очистить");
        clearButton.addActionListener(e -> clearTable());
        panel.add(clearButton);

        return panel;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"Время", "ISBN", "Название книги",
                "Старый статус", "Новый статус"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        statusChangeTable = new JTable(tableModel);
        statusChangeTable.setRowHeight(25);
        statusChangeTable.getTableHeader().setReorderingAllowed(false);

        // Настройка ширины колонок
        statusChangeTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        statusChangeTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        statusChangeTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        statusChangeTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        statusChangeTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        return new JScrollPane(statusChangeTable);
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        statusLabel = new JLabel("Статус: Остановлен");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(statusLabel);

        updateCountLabel = new JLabel("Обновлений: 0");
        updateCountLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(updateCountLabel);

        return panel;
    }

    private void startMonitoring() {
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        statusLabel.setText("Статус: ⚡ Активен - мониторинг изменений");
        statusLabel.setForeground(new Color(0, 150, 0));

        updateCount = 0;
        updateCountLabel.setText("Обновлений: 0");

        disposables.add(
                libraryService.simulateBookStatusChanges()
                        .observeOn(SwingScheduler.getInstance())
                        .subscribe(
                                change -> {
                                    String time = LocalDateTime.now().format(TIME_FORMATTER);
                                    tableModel.insertRow(0, new Object[]{
                                            time,
                                            change.isbn,
                                            change.title,
                                            change.oldStatus,
                                            change.newStatus
                                    });

                                    updateCount++;
                                    updateCountLabel.setText("Обновлений: " + updateCount);

                                    // Ограничиваем количество строк
                                    if (tableModel.getRowCount() > 100) {
                                        tableModel.removeRow(tableModel.getRowCount() - 1);
                                    }

                                    // Подсвечиваем изменение
                                    statusChangeTable.setRowSelectionInterval(0, 0);
                                },
                                error -> {
                                    stopMonitoring();
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка мониторинга: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                }
                        )
        );
    }

    private void stopMonitoring() {
        disposables.clear();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        statusLabel.setText("Статус: Остановлен");
        statusLabel.setForeground(Color.BLACK);
    }

    private void clearTable() {
        tableModel.setRowCount(0);
        updateCount = 0;
        updateCountLabel.setText("Обновлений: 0");
    }
}
