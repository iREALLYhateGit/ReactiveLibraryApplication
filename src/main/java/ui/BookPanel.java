package ui;

import entities.Book;
import enums.Genre;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import service.LibraryService;
import util.SwingScheduler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;


public class BookPanel extends JPanel {
    private final LibraryService libraryService;
    private final CompositeDisposable disposables;

    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JButton generateButton;
    private JButton loadButton;
    private JButton clearButton;
    private JSpinner countSpinner;
    private JComboBox<Genre> genreFilter;

    public BookPanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.disposables = new CompositeDisposable();

        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель управления
        add(createControlPanel(), BorderLayout.NORTH);

        // Таблица книг
        add(createTablePanel(), BorderLayout.CENTER);

        // Нижняя панель с прогрессом
        add(createProgressPanel(), BorderLayout.SOUTH);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        panel.add(new JLabel("Количество книг:"));
        countSpinner = new JSpinner(new SpinnerNumberModel(1000, 100, 100000, 100));
        panel.add(countSpinner);

        generateButton = new JButton("🔄 Сгенерировать и загрузить");
        generateButton.addActionListener(e -> generateAndLoadBooks());
        panel.add(generateButton);

        loadButton = new JButton("📖 Загрузить из БД");
        loadButton.addActionListener(e -> loadBooksFromDatabase());
        panel.add(loadButton);

        clearButton = new JButton("🗑️ Очистить БД");
        clearButton.addActionListener(e -> clearDatabase());
        panel.add(clearButton);

        panel.add(new JLabel("  |  Фильтр по жанру:"));
        genreFilter = new JComboBox<>(Genre.values());
        genreFilter.insertItemAt(null, 0);
        genreFilter.setSelectedIndex(0);
        genreFilter.addActionListener(e -> filterByGenre());
        panel.add(genreFilter);

        JButton exportButton = new JButton("💾 Экспорт");
        exportButton.addActionListener(e -> showExportDialog());
        panel.add(exportButton);

        return panel;
    }

    /**
     * Диалог выбора формата экспорта
     */
    private void showExportDialog() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для экспорта. Сначала загрузите книги.",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Диалог выбора формата
        String[] options = {"CSV", "JSON", "TXT (текст)", "Отмена"};
        int choice = JOptionPane.showOptionDialog(this,
                "Выберите формат экспорта:",
                "Экспорт данных",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 3 || choice == JOptionPane.CLOSED_OPTION) {
            return; // Отмена
        }

        // Собираем книги из таблицы
        disposables.add(
                libraryService.getAllBooks()
                        .toList()
                        .observeOn(util.SwingScheduler.getInstance())
                        .subscribe(
                                books -> {
                                    try {
                                        // Диалог сохранения файла
                                        JFileChooser fileChooser = new JFileChooser();
                                        fileChooser.setDialogTitle("Сохранить экспорт");

                                        String extension;
                                        switch (choice) {
                                            case 0: // CSV
                                                extension = ".csv";
                                                fileChooser.setSelectedFile(new File("books_export_" +
                                                        java.time.LocalDateTime.now().format(
                                                                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) +
                                                        extension));
                                                break;
                                            case 1: // JSON
                                                extension = ".json";
                                                fileChooser.setSelectedFile(new File("books_export_" +
                                                        java.time.LocalDateTime.now().format(
                                                                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) +
                                                        extension));
                                                break;
                                            case 2: // TXT
                                                extension = ".txt";
                                                fileChooser.setSelectedFile(new File("books_export_" +
                                                        java.time.LocalDateTime.now().format(
                                                                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) +
                                                        extension));
                                                break;
                                            default:
                                                return;
                                        }

                                        int result = fileChooser.showSaveDialog(this);
                                        if (result == JFileChooser.APPROVE_OPTION) {
                                            File file = fileChooser.getSelectedFile();

                                            // Выполняем экспорт
                                            File exportedFile;
                                            switch (choice) {
                                                case 0: // CSV
                                                    exportedFile = util.ExportService.exportBooksToCSV(books,
                                                            file.getAbsolutePath());
                                                    break;
                                                case 1: // JSON
                                                    exportedFile = util.ExportService.exportBooksToJSON(books,
                                                            file.getAbsolutePath());
                                                    break;
                                                case 2: // TXT
                                                    exportedFile = util.ExportService.exportBooksToText(books,
                                                            file.getAbsolutePath());
                                                    break;
                                                default:
                                                    return;
                                            }

                                            // Показываем успех
                                            int open = JOptionPane.showConfirmDialog(this,
                                                    String.format("Экспортировано %d книг в файл:\n%s\n\nОткрыть папку?",
                                                            books.size(), exportedFile.getAbsolutePath()),
                                                    "Экспорт завершен",
                                                    JOptionPane.YES_NO_OPTION,
                                                    JOptionPane.INFORMATION_MESSAGE);

                                            if (open == JOptionPane.YES_OPTION) {
                                                // Открываем папку с файлом
                                                try {
                                                    java.awt.Desktop.getDesktop().open(exportedFile.getParentFile());
                                                } catch (Exception ex) {
                                                    // Если не удалось открыть, просто игнорируем
                                                }
                                            }

                                            statusLabel.setText(String.format("Экспортировано %d книг в %s",
                                                    books.size(), exportedFile.getName()));
                                        }

                                    } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(this,
                                                "Ошибка экспорта: " + ex.getMessage(),
                                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                                    }
                                },
                                error -> {
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка загрузки данных: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                }
                        )
        );
    }


    private JScrollPane createTablePanel() {
        String[] columns = {"ISBN", "Название", "Жанр", "Автор ID",
                "Статус", "Цена", "Страниц", "Язык"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(tableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setRowHeight(25);
        bookTable.getTableHeader().setReorderingAllowed(false);

        return new JScrollPane(bookTable);
    }

    private JPanel createProgressPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        panel.add(progressBar, BorderLayout.CENTER);

        statusLabel = new JLabel("Готов");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void generateAndLoadBooks() {
        int count = (Integer) countSpinner.getValue();

        setButtonsEnabled(false);
        tableModel.setRowCount(0);
        progressBar.setValue(0);
        statusLabel.setText("Начинаем генерацию...");

        disposables.add(
                libraryService.generateAndLoadData(count)
                        .observeOn(SwingScheduler.getInstance())
                        .subscribe(
                                progress -> {
                                    progressBar.setValue(progress.progress);
                                    statusLabel.setText(progress.message);
                                },
                                error -> {
                                    setButtonsEnabled(true);
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                    statusLabel.setText("Ошибка: " + error.getMessage());
                                },
                                () -> {
                                    setButtonsEnabled(true);
                                    statusLabel.setText("Загрузка завершена! Загружаем данные в таблицу...");
                                    loadBooksFromDatabase();
                                }
                        )
        );
    }

    private void loadBooksFromDatabase() {
        setButtonsEnabled(false);
        tableModel.setRowCount(0);
        statusLabel.setText("Загрузка книг из БД...");

        AtomicInteger count = new AtomicInteger(0);

        disposables.add(
                libraryService.getAllBooks()
                        .observeOn(SwingScheduler.getInstance())
                        .subscribe(
                                book -> {
                                    addBookToTable(book);
                                    count.incrementAndGet();
                                    if (count.get() % 100 == 0) {
                                        statusLabel.setText(
                                                String.format("Загружено %d книг...", count.get()));
                                    }
                                },
                                error -> {
                                    setButtonsEnabled(true);
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка загрузки: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                },
                                () -> {
                                    setButtonsEnabled(true);
                                    statusLabel.setText(
                                            String.format("Загружено %d книг из БД", count.get()));
                                }
                        )
        );
    }

    private void filterByGenre() {
        Genre selectedGenre = (Genre) genreFilter.getSelectedItem();

        if (selectedGenre == null) {
            loadBooksFromDatabase();
            return;
        }

        setButtonsEnabled(false);
        tableModel.setRowCount(0);
        statusLabel.setText("Фильтрация по жанру: " + selectedGenre);

        AtomicInteger count = new AtomicInteger(0);

        disposables.add(
                libraryService.searchBooksAsync(selectedGenre, 100)
                        .observeOn(SwingScheduler.getInstance())
                        .subscribe(
                                book -> {
                                    addBookToTable(book);
                                    count.incrementAndGet();
                                },
                                error -> {
                                    setButtonsEnabled(true);
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка фильтрации: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                },
                                () -> {
                                    setButtonsEnabled(true);
                                    statusLabel.setText(
                                            String.format("Найдено %d книг жанра %s",
                                                    count.get(), selectedGenre));
                                }
                        )
        );
    }

    private void clearDatabase() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить все данные из БД?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setButtonsEnabled(false);
        statusLabel.setText("Очистка БД...");

        disposables.add(
                libraryService.clearAllData()
                        .observeOn(SwingScheduler.getInstance())
                        .subscribe(
                                success -> {
                                    tableModel.setRowCount(0);
                                    setButtonsEnabled(true);
                                    statusLabel.setText("БД очищена");
                                    JOptionPane.showMessageDialog(this,
                                            "База данных успешно очищена",
                                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                                },
                                error -> {
                                    setButtonsEnabled(true);
                                    JOptionPane.showMessageDialog(this,
                                            "Ошибка очистки: " + error.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                                }
                        )
        );
    }

    private void addBookToTable(Book book) {
        tableModel.addRow(new Object[]{
                book.getIsbn(),
                book.getTitle(),
                book.getGenre(),
                book.getAuthorId(),
                book.getStatus(),
                String.format("%.2f", book.getPrice()),
                book.getPageCount(),
                book.getLanguage()
        });
    }

    private void setButtonsEnabled(boolean enabled) {
        generateButton.setEnabled(enabled);
        loadButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        countSpinner.setEnabled(enabled);
        genreFilter.setEnabled(enabled);
    }
}
