package ui;

import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import service.LibraryService;
import util.SwingScheduler;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private final LibraryService libraryService;
    private final CompositeDisposable disposables;

    private JTabbedPane tabbedPane;
    private BookPanel bookPanel;
    private RealtimePanel realtimePanel;
    private StatisticsPanel statisticsPanel;
    private EventLogPanel eventLogPanel;

    public MainWindow() {
        this.libraryService = new LibraryService();
        this.disposables = new CompositeDisposable();

        initializeUI();
        setupEventListeners();
    }

    private void initializeUI() {
        setTitle("Реактивная Библиотека - RxJava Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);

        // Создаем панели
        bookPanel = new BookPanel(libraryService);
        realtimePanel = new RealtimePanel(libraryService);
        statisticsPanel = new StatisticsPanel(libraryService);
        eventLogPanel = new EventLogPanel();

        // Создаем вкладки
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📚 Книги", bookPanel);
        tabbedPane.addTab("⚡ Real-time обновления", realtimePanel);
        tabbedPane.addTab("📊 Статистика", statisticsPanel);
        tabbedPane.addTab("📋 Лог событий", eventLogPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Панель управления
        add(createControlPanel(), BorderLayout.SOUTH);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel statusLabel = new JLabel("Готов к работе");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(statusLabel);

        return panel;
    }

    private void setupEventListeners() {
        // Подписываемся на события библиотеки
        disposables.add(
                libraryService.getEventStream()
                        .observeOn(SwingScheduler.getInstance())
                        .subscribe(
                                event -> eventLogPanel.addEvent(event),
                                error -> JOptionPane.showMessageDialog(this,
                                        "Ошибка: " + error.getMessage(),
                                        "Ошибка", JOptionPane.ERROR_MESSAGE)
                        )
        );
    }

    @Override
    public void dispose() {
        disposables.dispose();
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}
