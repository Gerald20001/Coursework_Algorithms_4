import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

public class AlgorithmSolver {

    // --- Допоміжний метод для пошуку зовнішнього контуру ---
    public static Rectangle findBoundingBox(List<Rectangle> group) {
        if (group == null || group.isEmpty()) return null;

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (Rectangle rect : group) {
            minX = Math.min(minX, rect.getX1());
            minY = Math.min(minY, rect.getY1());
            maxX = Math.max(maxX, rect.getX2());
            maxY = Math.max(maxY, rect.getY2());
        }
        return new Rectangle(0, minX, minY, maxX, maxY);
    }

    // =========================================================================
    // АЛГОРИТМ 1: Пошук у глибину (DFS) - Складність O(N^2)
    // Оптимізований алгоритм для знаходження зв'язаних компонентів
    // =========================================================================
public static List<List<Rectangle>> solveDFS(List<Rectangle> allRects) {
        // Список, що містить усі знайдені групи перетинів
        List<List<Rectangle>> intersectionGroups = new ArrayList<>();

        // Набір для відстеження вже відвіданих прямокутників. Це запобігає
        // повторній обробці прямокутників і забезпечує O(N^2) складність.
        Set<Rectangle> visited = new HashSet<>();

        // 1. Ітерація по всіх прямокутниках
        // Кожен прямокутник, який ще не був відвіданий, стає початком нової групи.
        for (Rectangle rect : allRects) {
            if (!visited.contains(rect)) {
                // Прямокутник 'rect' є лідером нової зв'язаної компоненти.
                List<Rectangle> currentGroup = new ArrayList<>();
                Stack<Rectangle> stack = new Stack<>(); // Стек для реалізації DFS

                // Ініціалізація DFS
                stack.push(rect);
                visited.add(rect);

                // 2. Обхід у глибину (DFS) для знаходження всієї зв'язаної компоненти
                while (!stack.isEmpty()) {
                    Rectangle current = stack.pop();
                    currentGroup.add(current); // Додаємо поточний прямокутник до групи

                    // 3. Пошук сусідів: Ітерація по ВСІХ прямокутниках
                    // Перевірка кожного невідвіданого прямокутника на перетин
                    // з поточним. Цей вкладений цикл забезпечує складність O(N^2).
                    for (Rectangle neighbor : allRects) {
                        // Перевіряємо дві умови:
                        // а) Чи сусід ще не був доданий до жодної групи?
                        // б) Чи перетинаються поточний і сусідній прямокутники?
                        if (!visited.contains(neighbor) && current.intersects(neighbor)) {
                            visited.add(neighbor); // Позначаємо як відвіданий
                            stack.push(neighbor);   // Додаємо до стека для подальшого обходу
                        }
                    }
                }

                // Після того, як стек спорожнів, ми знайшли повну зв'язану компоненту.
                intersectionGroups.add(currentGroup);
            }
        }

        // Повертаємо список усіх знайдених груп
        return intersectionGroups;
    }

    // =========================================================================
    // АЛГОРИТМ 2: Груба Сила
    // =========================================================================
    public static List<List<Rectangle>> solveBruteForce(List<Rectangle> allRects) {
        // Кожна група починається з одного прямокутника
        List<List<Rectangle>> groups = new ArrayList<>();
        for (Rectangle rect : allRects) {
            List<Rectangle> newGroup = new ArrayList<>();
            newGroup.add(rect);
            groups.add(newGroup);
        }

        boolean merged = true;
        // Цей зовнішній цикл виконується, доки відбуваються об'єднання груп.
        while (merged) {
            merged = false;
            // Перевіряємо кожну пару прямокутників (i та j)
            for (int i = 0; i < groups.size(); i++) {
                for (int j = i + 1; j < groups.size(); j++) {

                    List<Rectangle> group1 = groups.get(i);
                    List<Rectangle> group2 = groups.get(j);
                    boolean foundIntersection = false;

                    // Цикл 3 (k, l): Перевіряємо, чи перетинається ХОЧ ОДИН
                    // прямокутник із group1 з ХОЧ ОДНИМ прямокутником із group2.
                    // Це робить цей етап О(N^2) або в найгіршому випадку O(N^3)
                    // в рамках одного обходу, якщо розміри груп великі.
                    for (Rectangle r1 : group1) {
                        for (Rectangle r2 : group2) {
                            if (r1.intersects(r2)) {
                                foundIntersection = true;
                                break;
                            }
                        }
                        if (foundIntersection) break;
                    }

                    if (foundIntersection) {
                        // Об'єднуємо group2 у group1
                        group1.addAll(group2);
                        // Видаляємо group2
                        groups.remove(j);
                        merged = true;
                        j--; // Коригуємо індекс після видалення
                        // Починаємо обхід спочатку, оскільки відбулося об'єднання
                        i = -1;
                        break;
                    }
                }
                if (i == -1) break;
            }
        }
        return groups;
    }
}