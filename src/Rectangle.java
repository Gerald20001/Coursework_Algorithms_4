public class Rectangle {
    private int id;
    private int x1, y1, x2, y2;
    // Використання масиву (структура даних 1) для зберігання координат вершин
    private Point[] vertices = new Point[4];

    public Rectangle(int id, int x1, int y1, int x2, int y2) {
        this.id = id;
        // Нормалізація координат: x1 має бути меншим за x2, y1 меншим за y2
        this.x1 = Math.min(x1, x2);
        this.y1 = Math.min(y1, y2);
        this.x2 = Math.max(x1, x2);
        this.y2 = Math.max(y1, y2);

        // Зберігаємо вершини для зручності
        vertices[0] = new Point(this.x1, this.y1);
        vertices[1] = new Point(this.x2, this.y1);
        vertices[2] = new Point(this.x2, this.y2);
        vertices[3] = new Point(this.x1, this.y2);
    }

    // Методи-гетери
    public int getX1() { return x1; }
    public int getY1() { return y1; }
    public int getX2() { return x2; }
    public int getY2() { return y2; }
    public int getId() { return id; }

    // Перевірка чи один прямокутник повністю вкладений в інший
    private boolean isContainedIn(Rectangle other) {
        return this.x1 >= other.x1 && this.x2 <= other.x2 &&
               this.y1 >= other.y1 && this.y2 <= other.y2;
    }

    // Перевірка чи інший прямокутник повністю вкладений в цей
    private boolean contains(Rectangle other) {
        return other.x1 >= this.x1 && other.x2 <= this.x2 &&
               other.y1 >= this.y1 && other.y2 <= this.y2;
    }

    // --- ОНОВЛЕНИЙ МЕТОД ---
    // Перевірка на перетин (включає дотик, але виключає вкладення)
    public boolean intersects(Rectangle other) {
        // Перевіряємо чи один прямокутник повністю вкладений в інший
        if (this.isContainedIn(other) || this.contains(other)) {
            return false; // Вкладення не вважається перетином
        }

        // Звичайна перевірка на перетин (включаючи дотик граней)
        return this.x1 <= other.x2 && this.x2 >= other.x1 &&
               this.y1 <= other.y2 && this.y2 >= other.y1;
    }
}