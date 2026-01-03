import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RectangleGenerator {

    // Метод для випадкової генерації N прямокутників (без змін)
    public static List<Rectangle> generateRandomRectangles(int N, int maxCoord) {
        List<Rectangle> rectangles = new ArrayList<>();
        Random random = new Random();
        int minSize = 20; // Мінімальний розмір сторони
        int maxSize = 100; // Максимальний розмір сторони

        for (int i = 1; i <= N; i++) {
            int x1 = random.nextInt(maxCoord - maxSize);
            int y1 = random.nextInt(maxCoord - maxSize);
            int width = random.nextInt(maxSize - minSize) + minSize;
            int height = random.nextInt(maxSize - minSize) + minSize;
            int x2 = x1 + width;
            int y2 = y1 + height;
            rectangles.add(new Rectangle(i, x1, y1, x2, y2));
        }
        return rectangles;
    }

    // --- ОНОВЛЕНИЙ МЕТОД: Зчитування прямокутників із файлу ---
    public static List<Rectangle> loadRectanglesFromFile(File file) throws FileNotFoundException, NumberFormatException {
        List<Rectangle> rectangles = new ArrayList<>();
        Scanner scanner = new Scanner(file);
        int rectId = 1;

        // Регулярний вираз для пошуку координат x1, y1, x2, y2, незалежно від тексту навколо.
        // Це робить парсинг стійким до формату "Rectangle N: x1=A; y1=B;..."
        // Він шукає: x1=ЧИСЛО; y1=ЧИСЛО; x2=ЧИСЛО; y2=ЧИСЛО;
        Pattern pattern = Pattern.compile("x1=(\\d+);\\s*y1=(\\d+);\\s*x2=(\\d+);\\s*y2=(\\d+);", Pattern.CASE_INSENSITIVE);


        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            Matcher matcher = pattern.matcher(line);

            if (matcher.find()) {
                try {
                    // Групи регулярного виразу відповідають послідовності чисел
                    int x1 = Integer.parseInt(matcher.group(1));
                    int y1 = Integer.parseInt(matcher.group(2));
                    int x2 = Integer.parseInt(matcher.group(3));
                    int y2 = Integer.parseInt(matcher.group(4));

                    // ВАЖЛИВО: Перевірка на коректність координат
                    if (x1 < 0 || y1 < 0 || x2 < 0 || y2 < 0) {
                         System.err.println("Попередження: Координати мають бути невід'ємними. Пропускаємо рядок: " + line);
                         continue;
                    }

                    rectangles.add(new Rectangle(rectId++, x1, y1, x2, y2));

                } catch (NumberFormatException e) {
                    // Цей блок, ймовірно, не буде виконано, оскільки regex вже перевірив наявність чисел
                    throw new NumberFormatException("Некоректне числове значення в рядку: " + line);
                }
            } else {
                 System.err.println("Попередження: Рядок не відповідає очікуваному формату (x1=N; y1=N; x2=N; y2=N;). Пропускаємо рядок: " + line);
            }
        }
        scanner.close();
        return rectangles;
    }
}