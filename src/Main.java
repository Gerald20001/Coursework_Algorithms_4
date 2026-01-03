import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Main {
    // Константи
    private static final int WINDOW_WIDTH = 1100;
    private static final int WINDOW_HEIGHT = 750;
    private static final int MAX_COORDINATE = 600;

    // Елементи GUI
    private static JTextField rectCountField;
    private static JRadioButton dfsButton;
    private static JRadioButton bfsButton;
    private static JLabel timeOutputLabel;
    private static JLabel statusLabel; // Для координат миші
    private static DrawingPanel drawingPanel;
    private static JButton toggleButton;

    private static JRadioButton generateRandomButton;
    private static JRadioButton loadFromFileButton;
    private static JTextField filePathField;
    private static File selectedFile = null;

    // Кольори інтерфейсу
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180); // Steel Blue
    private static final Color ACCENT_COLOR = new Color(34, 139, 34);   // Forest Green
    private static final Color BG_COLOR = new Color(245, 245, 250);     // Very Light Gray

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Курсова Робота №4: Аналіз Алгоритмів");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLayout(new BorderLayout());

        // Головна панель з відступами
        JPanel mainContent = new JPanel(new BorderLayout(15, 15));
        mainContent.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainContent.setBackground(BG_COLOR);

        // --- Ліва панель керування ---
        JPanel controlPanel = createControlPanel();
        mainContent.add(controlPanel, BorderLayout.WEST);

        // --- Центральна панель (Малювання) ---
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);

        // Створення DrawingPanel
        drawingPanel = new DrawingPanel(new ArrayList<>());
        drawingPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

        // Статус бар для координат
        statusLabel = new JLabel(" Координати: (0, 0)");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusLabel.setBorder(new EmptyBorder(5, 0, 0, 0));

        // Передаємо лейбл в drawingPanel, щоб він оновлювався при русі миші
        drawingPanel.setStatusLabel(statusLabel);

        centerWrapper.add(drawingPanel, BorderLayout.CENTER);
        centerWrapper.add(statusLabel, BorderLayout.SOUTH);

        mainContent.add(centerWrapper, BorderLayout.CENTER);

        frame.add(mainContent);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(320, WINDOW_HEIGHT));
        panel.setOpaque(false); // Прозорий, щоб видно було фон mainContent

        // 1. Секція Джерела Даних
        JPanel sourcePanel = createStyledGroupPanel("1. Вхідні Дані");

        generateRandomButton = new JRadioButton("Випадкова генерація", true);
        loadFromFileButton = new JRadioButton("Зчитати з файлу");
        ButtonGroup sourceGroup = new ButtonGroup();
        sourceGroup.add(generateRandomButton);
        sourceGroup.add(loadFromFileButton);

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        inputRow.setOpaque(false);
        inputRow.add(new JLabel("Кількість (N): "));
        rectCountField = new JTextField("50", 8);
        inputRow.add(rectCountField);

        JPanel fileRow = new JPanel(new BorderLayout(5, 0));
        fileRow.setOpaque(false);
        filePathField = new JTextField("Файл не обрано");
        filePathField.setEditable(false);
        JButton fileBtn = new JButton("📁");
        fileBtn.setToolTipText("Обрати файл");
        fileBtn.addActionListener(e -> selectFile());
        fileRow.add(filePathField, BorderLayout.CENTER);
        fileRow.add(fileBtn, BorderLayout.EAST);

        sourcePanel.add(generateRandomButton);
        sourcePanel.add(inputRow);
        sourcePanel.add(Box.createVerticalStrut(5));
        sourcePanel.add(loadFromFileButton);
        sourcePanel.add(fileRow);

        // 2. Секція Алгоритму
        JPanel algoPanel = createStyledGroupPanel("2. Алгоритм");
        dfsButton = new JRadioButton("DFS (Пошук у глибину)", true);
        bfsButton = new JRadioButton("Brute Force (Перебір)");
        ButtonGroup algoGroup = new ButtonGroup();
        algoGroup.add(dfsButton);
        algoGroup.add(bfsButton);

        algoPanel.add(dfsButton);
        algoPanel.add(Box.createVerticalStrut(5));
        algoPanel.add(bfsButton);

        // 3. Секція Дій
        JPanel actionPanel = createStyledGroupPanel("3. Керування");

        JButton runButton = createStyledButton("▶ ЗАПУСТИТИ АНАЛІЗ", ACCENT_COLOR);
        runButton.addActionListener(e -> runAnalysis());

        toggleButton = createStyledButton("👁 Показати/Приховати Контури", PRIMARY_COLOR);
        toggleButton.setEnabled(false);
        toggleButton.addActionListener(e -> toggleContours());

        actionPanel.add(runButton);
        actionPanel.add(Box.createVerticalStrut(10));
        actionPanel.add(toggleButton);

        // 4. Секція Результатів
        JPanel resultPanel = createStyledGroupPanel("4. Статистика");
        timeOutputLabel = new JLabel("<html>Час: <b>---</b><br>Прямокутників: <b>0</b><br>Груп: <b>0</b></html>");
        timeOutputLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultPanel.add(timeOutputLabel);

        // Додавання всіх панелей
        panel.add(sourcePanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(algoPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(actionPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(resultPanel);
        panel.add(Box.createVerticalGlue()); // Притискаємо все вгору

        // Логіка перемикання полів
        generateRandomButton.addActionListener(e -> updateSourceFields());
        loadFromFileButton.addActionListener(e -> updateSourceFields());
        updateSourceFields();

        return panel;
    }

    // Допоміжний метод для створення гарних рамок груп
    private static JPanel createStyledGroupPanel(String title) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200)),
                        title, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                        new Font("SansSerif", Font.BOLD, 12), PRIMARY_COLOR),
                new EmptyBorder(10, 10, 10, 10)
        ));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    // Допоміжний метод для стильних кнопок
    private static JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    private static void updateSourceFields() {
        boolean isRandom = generateRandomButton.isSelected();
        rectCountField.setEnabled(isRandom);
        filePathField.setEnabled(!isRandom);
    }

    private static void selectFile() {
        JFileChooser fileChooser = new JFileChooser();
        int ret = fileChooser.showOpenDialog(null);
        if (ret == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            filePathField.setText(selectedFile.getName());
            loadFromFileButton.setSelected(true);
            updateSourceFields();
        }
    }

    private static void toggleContours() {
        if (drawingPanel != null) drawingPanel.toggleContourVisibility();
    }

    private static void runAnalysis() {
        // ... (ЛОГІКА ЗАЛИШАЄТЬСЯ ТАКОЮ Ж, ЯК БУЛА РАНІШЕ) ...
        // Копіюємо вміст методу runAnalysis з попереднього варіанту Main.java
        // Для економії місця тут, вставте тіло методу runAnalysis з вашого
        // попереднього робочого коду. Єдина зміна - оновлення тексту timeOutputLabel
        // тепер підтримує HTML форматування, як задано вище.

        List<Rectangle> rectangles;
        try {
            if (generateRandomButton.isSelected()) {
                int N = Integer.parseInt(rectCountField.getText());
                if (N <= 0 || N > 1000) { // Збільшили ліміт для тестів
                    JOptionPane.showMessageDialog(null, "Введіть N (1-1000).", "Помилка", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                rectangles = RectangleGenerator.generateRandomRectangles(N, MAX_COORDINATE);
            } else {
                if (selectedFile == null) return;
                rectangles = RectangleGenerator.loadRectanglesFromFile(selectedFile);
            }

            List<List<Rectangle>> intersectionGroups;
            long start = System.nanoTime();
            String algoName = dfsButton.isSelected() ? "DFS" : "Brute Force";

            if (dfsButton.isSelected()) {
                intersectionGroups = AlgorithmSolver.solveDFS(rectangles);
            } else {
                intersectionGroups = AlgorithmSolver.solveBruteForce(rectangles);
            }

            double duration = (System.nanoTime() - start) / 1_000_000.0;

            int groupsCount = 0;
            for(List<Rectangle> g : intersectionGroups) if(g.size() > 1) groupsCount++;

            // Гарне форматування результату
            timeOutputLabel.setText(String.format(
                "<html>Час: <font color='blue'>%.3f мс</font><br>" +
                "Прямокутників: <b>%d</b><br>" +
                "Груп перетинів: <font color='green'><b>%d</b></font></html>",
                duration, rectangles.size(), groupsCount));

            drawingPanel.updateData(rectangles, intersectionGroups);
            toggleButton.setEnabled(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Помилка: " + ex.getMessage());
        }
    }
}