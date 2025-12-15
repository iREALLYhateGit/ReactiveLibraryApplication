package ui;

import database.repositories.BookRepository;
import enums.BookStatus;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import service.LibraryService;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class StatisticsPanel extends JPanel {
    private final LibraryService libraryService;
    private final CompositeDisposable disposables;

    private JLabel bookCountLabel;
    private JLabel authorCountLabel;
    private JLabel readerCountLabel;
    private JLabel avgPriceLabel;
    private JLabel totalValueLabel;

    // Прогресс-бары для наглядности
    private JProgressBar availableProgressBar;
    private JProgressBar borrowedProgressBar;
    private JProgressBar reservedProgressBar;

    // Метки для статусов
    private JLabel availableCountLabel;
    private JLabel borrowedCountLabel;
    private JLabel reservedCountLabel;

    private ChartPanel genreChartPanel;
    private ChartPanel priceChartPanel;
    private ChartPanel statusChartPanel;

    private JButton startButton;
    private JButton stopButton;
    private JLabel updateLabel;
    private JLabel updateCounterLabel;

    private int updateCounter = 0;

    // Анимация мигания при обновлении
    private Timer blinkTimer;

    public StatisticsPanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.disposables = new CompositeDisposable();

        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createControlPanel(), BorderLayout.NORTH);
        add(createChartsPanel(), BorderLayout.CENTER);
        add(createStatsPanel(), BorderLayout.EAST);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Управление"));

        JLabel descLabel = new JLabel(
                "📊 Автоматическое обновление каждые 3 секунд");
        descLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(descLabel);

        panel.add(Box.createHorizontalStrut(20));

        startButton = new JButton("▶️ Начать обновление");
        startButton.addActionListener(e -> startAutoUpdate());
        panel.add(startButton);

        stopButton = new JButton("⏸️ Остановить");
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopAutoUpdate());
        panel.add(stopButton);

        JButton refreshButton = new JButton("🔄 Обновить сейчас");
        refreshButton.addActionListener(e -> updateStatistics());
        panel.add(refreshButton);

        panel.add(Box.createHorizontalStrut(20));

        updateCounterLabel = new JLabel("Обновлений: 0");
        updateCounterLabel.setFont(new Font("Arial", Font.BOLD, 12));
        updateCounterLabel.setForeground(new Color(0, 150, 0));
        panel.add(updateCounterLabel);

        return panel;
    }

    private JPanel createChartsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));

        genreChartPanel = createEmptyGenreChart();
        panel.add(genreChartPanel);

        priceChartPanel = createEmptyPriceChart();
        panel.add(priceChartPanel);

        statusChartPanel = createEmptyStatusChart();
        panel.add(statusChartPanel);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("📊 Live статистика"));
        panel.setPreferredSize(new Dimension(280, 0));

        panel.add(Box.createVerticalStrut(10));

        // Основные счетчики с анимированными цифрами
        bookCountLabel = createAnimatedStatLabel("0");
        panel.add(createStatContainer("📚 Книг:", bookCountLabel));
        panel.add(Box.createVerticalStrut(15));

        authorCountLabel = createAnimatedStatLabel("0");
        panel.add(createStatContainer("✍️ Авторов:", authorCountLabel));
        panel.add(Box.createVerticalStrut(15));

        readerCountLabel = createAnimatedStatLabel("0");
        panel.add(createStatContainer("👥 Читателей:", readerCountLabel));
        panel.add(Box.createVerticalStrut(20));

        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(15));

        // Финансы
        JLabel financeHeader = new JLabel("💰 Финансы");
        financeHeader.setFont(new Font("Arial", Font.BOLD, 14));
        financeHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(financeHeader);
        panel.add(Box.createVerticalStrut(10));

        avgPriceLabel = new JLabel("$0.00");
        avgPriceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        avgPriceLabel.setForeground(new Color(0, 120, 0));
        panel.add(createSimpleRow("Средняя цена:", avgPriceLabel));
        panel.add(Box.createVerticalStrut(5));

        totalValueLabel = new JLabel("$0.00");
        totalValueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalValueLabel.setForeground(new Color(0, 150, 0));
        panel.add(createSimpleRow("Общая стоимость:", totalValueLabel));

        panel.add(Box.createVerticalStrut(20));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(15));

        // Динамические статусы книг с прогресс-барами
        JLabel statusHeader = new JLabel("📖 Статусы книг (Live)");
        statusHeader.setFont(new Font("Arial", Font.BOLD, 14));
        statusHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(statusHeader);
        panel.add(Box.createVerticalStrut(10));

        // Доступно
        availableCountLabel = new JLabel("0");
        availableCountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        availableCountLabel.setForeground(new Color(0, 150, 0));
        panel.add(createProgressRow("✅ Доступно:", availableCountLabel,
                availableProgressBar = createStyledProgressBar(Color.GREEN)));
        panel.add(Box.createVerticalStrut(8));

        // Выдано
        borrowedCountLabel = new JLabel("0");
        borrowedCountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        borrowedCountLabel.setForeground(new Color(200, 100, 0));
        panel.add(createProgressRow("📤 Выдано:", borrowedCountLabel,
                borrowedProgressBar = createStyledProgressBar(Color.ORANGE)));
        panel.add(Box.createVerticalStrut(8));

        // Забронировано
        reservedCountLabel = new JLabel("0");
        reservedCountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        reservedCountLabel.setForeground(new Color(0, 100, 200));
        panel.add(createProgressRow("🔖 Забронировано:", reservedCountLabel,
                reservedProgressBar = createStyledProgressBar(Color.BLUE)));

        panel.add(Box.createVerticalStrut(20));

        // Индикатор обновления
        updateLabel = new JLabel("⏸ Остановлено");
        updateLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        updateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(updateLabel);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JProgressBar createStyledProgressBar(Color color) {
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(color);
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return progressBar;
    }

    private JPanel createProgressRow(String title, JLabel countLabel, JProgressBar progressBar) {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        // Строка с заголовком и счетчиком
        JPanel headerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        headerRow.add(titleLabel);
        headerRow.add(countLabel);

        container.add(headerRow);
        container.add(progressBar);

        return container;
    }

    private JPanel createStatContainer(String title, JLabel valueLabel) {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        container.add(titleLabel);
        container.add(valueLabel);

        return container;
    }

    private JLabel createAnimatedStatLabel(String value) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Arial", Font.BOLD, 32));
        label.setForeground(new Color(0, 100, 200));
        return label;
    }

    private JPanel createSimpleRow(String title, JLabel valueLabel) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        row.add(titleLabel);
        row.add(valueLabel);

        return row;
    }

    private ChartPanel createEmptyGenreChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        JFreeChart chart = ChartFactory.createPieChart(
                "Распределение книг по жанрам",
                dataset,
                true, true, false
        );
        return new ChartPanel(chart);
    }

    private ChartPanel createEmptyPriceChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        JFreeChart chart = ChartFactory.createBarChart(
                "Средняя цена по жанрам",
                "Жанр",
                "Цена ($)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );
        return new ChartPanel(chart);
    }

    private ChartPanel createEmptyStatusChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        JFreeChart chart = ChartFactory.createPieChart(
                "Статусы книг",
                dataset,
                true, true, false
        );
        return new ChartPanel(chart);
    }

    private void startAutoUpdate() {
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        updateCounter = 0;

        updateLabel.setText("⚡ Обновление активно...");
        updateLabel.setForeground(new Color(0, 150, 0));

        // Обновление каждую 3 секунду
        disposables.add(
                libraryService.getRealtimeStatistics()
                        .sample(3, java.util.concurrent.TimeUnit.SECONDS) // Каждую секунду
                        .observeOn(util.SwingScheduler.getInstance())
                        .subscribe(
                                stats -> {
                                    updateCounter++;
                                    updateCounterLabel.setText("Обновлений: " + updateCounter);
                                    blinkUpdate();
                                    updateUI(stats);
                                },
                                error -> {
                                    stopAutoUpdate();
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                }
                        )
        );
    }

    private void stopAutoUpdate() {
        disposables.clear();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);

        updateLabel.setText("⏸ Остановлено");
        updateLabel.setForeground(Color.GRAY);

        if (blinkTimer != null) {
            blinkTimer.stop();
        }
    }

    private void updateStatistics() {
        blinkUpdate();

        disposables.add(
                libraryService.getRealtimeStatistics()
                        .take(1)
                        .observeOn(util.SwingScheduler.getInstance())
                        .subscribe(
                                stats -> {
                                    updateCounter++;
                                    updateCounterLabel.setText("Обновлений: " + updateCounter);
                                    updateUI(stats);
                                },
                                error -> JOptionPane.showMessageDialog(this,
                                        "Ошибка: " + error.getMessage(),
                                        "Ошибка", JOptionPane.ERROR_MESSAGE)
                        )
        );
    }

    /**
     * Анимация мигания при обновлении
     */
    private void blinkUpdate() {
        if (blinkTimer != null && blinkTimer.isRunning()) {
            blinkTimer.stop();
        }

        final Color originalColor = updateLabel.getForeground();
        final Color blinkColor = new Color(255, 100, 0);

        blinkTimer = new Timer(150, null);
        final int[] blinkCount = {0};

        blinkTimer.addActionListener(e -> {
            if (blinkCount[0] % 2 == 0) {
                updateLabel.setForeground(blinkColor);
            } else {
                updateLabel.setForeground(originalColor);
            }

            blinkCount[0]++;
            if (blinkCount[0] >= 4) {
                blinkTimer.stop();
                updateLabel.setForeground(originalColor);
            }
        });

        blinkTimer.start();
    }

    private void updateUI(LibraryService.Statistics stats) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);

        // Анимация изменения чисел
        animateNumberChange(bookCountLabel, stats.bookCount, numberFormat);
        animateNumberChange(authorCountLabel, stats.authorCount, numberFormat);
        animateNumberChange(readerCountLabel, stats.readerCount, numberFormat);

        // Финансовая статистика
        if (!stats.genreStats.isEmpty()) {
            double avgPrice = stats.genreStats.stream()
                    .mapToDouble(s -> s.avgPrice)
                    .average()
                    .orElse(0.0);

            double totalValue = stats.genreStats.stream()
                    .mapToDouble(s -> s.avgPrice * s.count)
                    .sum();

            avgPriceLabel.setText(currencyFormat.format(avgPrice));
            totalValueLabel.setText(currencyFormat.format(totalValue));
        }

        // Обновляем статусы с прогресс-барами
        disposables.add(
                libraryService.getAllBooks()
                        .toList()
                        .observeOn(util.SwingScheduler.getInstance())
                        .subscribe(
                                books -> {
                                    if (!books.isEmpty()) {
                                        Map<BookStatus, Long> statusCounts = books.stream()
                                                .collect(Collectors.groupingBy(
                                                        b -> b.getStatus(),
                                                        Collectors.counting()
                                                ));

                                        long total = books.size();
                                        long available = statusCounts.getOrDefault(BookStatus.AVAILABLE, 0L);
                                        long borrowed = statusCounts.getOrDefault(BookStatus.BORROWED, 0L);
                                        long reserved = statusCounts.getOrDefault(BookStatus.RESERVED, 0L);

                                        // Обновляем прогресс-бары с анимацией
                                        animateProgressBar(availableProgressBar, (int)((available * 100) / total));
                                        animateProgressBar(borrowedProgressBar, (int)((borrowed * 100) / total));
                                        animateProgressBar(reservedProgressBar, (int)((reserved * 100) / total));

                                        availableCountLabel.setText(String.valueOf(available));
                                        borrowedCountLabel.setText(String.valueOf(borrowed));
                                        reservedCountLabel.setText(String.valueOf(reserved));

                                        updateStatusChart(statusCounts);
                                    }
                                }
                        )
        );

        updateGenreChart(stats.genreStats);
        updatePriceChart(stats.genreStats);

        updateLabel.setText("⚡ Обновлено: " +
                java.time.LocalTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /**
     * Анимация изменения числа
     */
    private void animateNumberChange(JLabel label, long targetValue, NumberFormat format) {
        String currentText = label.getText().replace(",", "");
        long currentValue;

        try {
            currentValue = Long.parseLong(currentText);
        } catch (NumberFormatException e) {
            currentValue = 0;
        }

        if (currentValue == targetValue) {
            return;
        }

        // Плавная анимация
        Timer timer = new Timer(30, null);
        final long diff = targetValue - currentValue;
        final int steps = 10;
        final long[] step = {0};

        long finalCurrentValue = currentValue;
        timer.addActionListener(e -> {
            step[0]++;
            long newValue = finalCurrentValue + (diff * step[0]) / steps;
            label.setText(format.format(newValue));

            if (step[0] >= steps) {
                label.setText(format.format(targetValue));
                timer.stop();
            }
        });

        timer.start();
    }

    /**
     * Анимация прогресс-бара
     */
    private void animateProgressBar(JProgressBar progressBar, int targetValue) {
        int currentValue = progressBar.getValue();

        if (currentValue == targetValue) {
            return;
        }

        Timer timer = new Timer(20, null);
        final int diff = targetValue - currentValue;
        final int steps = 15;
        final int[] step = {0};

        timer.addActionListener(e -> {
            step[0]++;
            int newValue = currentValue + (diff * step[0]) / steps;
            progressBar.setValue(newValue);

            if (step[0] >= steps) {
                progressBar.setValue(targetValue);
                timer.stop();
            }
        });

        timer.start();
    }

    private void updateGenreChart(List<BookRepository.GenreStats> genreStats) {
        DefaultPieDataset dataset = new DefaultPieDataset();

        for (BookRepository.GenreStats stat : genreStats) {
            dataset.setValue(stat.genre.name(), stat.count);
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Распределение книг по жанрам",
                dataset,
                true, true, false
        );

        genreChartPanel.setChart(chart);
    }

    private void updatePriceChart(List<BookRepository.GenreStats> genreStats) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        genreStats.stream()
                .sorted((a, b) -> Double.compare(b.avgPrice, a.avgPrice))
                .limit(10)
                .forEach(stat -> {
                    dataset.addValue(stat.avgPrice, "Цена", stat.genre.name());
                });

        JFreeChart chart = ChartFactory.createBarChart(
                "Топ 10 жанров по цене",
                "Жанр",
                "Средняя цена ($)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        priceChartPanel.setChart(chart);
    }

    private void updateStatusChart(Map<BookStatus, Long> statusCounts) {
        DefaultPieDataset dataset = new DefaultPieDataset();

        statusCounts.forEach((status, count) -> {
            String label = switch (status) {
                case AVAILABLE -> "Доступно";
                case BORROWED -> "Выдано";
                case RESERVED -> "Забронировано";
                case UNDER_REPAIR -> "На реставрации";
                case LOST -> "Потеряно";
            };
            dataset.setValue(label, count);
        });

        JFreeChart chart = ChartFactory.createPieChart(
                "Статусы книг",
                dataset,
                true, true, false
        );

        statusChartPanel.setChart(chart);
    }
}
