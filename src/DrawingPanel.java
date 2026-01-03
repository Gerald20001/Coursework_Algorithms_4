import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DrawingPanel extends JPanel {
    private List<Rectangle> allRectangles;
    private List<Shape> groupContours;
    private List<Color> groupColors;
    private boolean contourVisible = true;
    private JLabel statusLabel; // Посилання на лейбл статусу

    public DrawingPanel(List<Rectangle> rectangles) {
        this.allRectangles = rectangles;
        this.groupContours = new ArrayList<>();
        this.groupColors = new ArrayList<>();
        this.setBackground(Color.WHITE);

        // Додаємо відстеження миші
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (statusLabel != null) {
                    statusLabel.setText(String.format(" Координати: (%d, %d)", e.getX(), e.getY()));
                }
            }
        });
    }

    public void setStatusLabel(JLabel label) {
        this.statusLabel = label;
    }

    public void toggleContourVisibility() {
        this.contourVisible = !this.contourVisible;
        repaint();
    }

    public boolean isContourVisible() {
        return contourVisible;
    }

    public void updateData(List<Rectangle> rectangles, List<List<Rectangle>> groups) {
        this.allRectangles = rectangles;
        this.groupContours = new ArrayList<>();
        this.groupColors = new ArrayList<>();
        this.contourVisible = true;

        for (List<Rectangle> group : groups) {
            if (group.size() > 1) {
                Area groupArea = new Area();
                for (Rectangle rect : group) {
                    // +1 до ширини/висоти, щоб Area коректно захоплювала межі
                    groupArea.add(new Area(new Rectangle2D.Double(
                            rect.getX1(), rect.getY1(),
                            rect.getX2() - rect.getX1() + 1,
                            rect.getY2() - rect.getY1() + 1
                    )));
                }
                this.groupContours.add(groupArea);
                this.groupColors.add(generateRandomColor());
            }
        }
        repaint();
    }

    private Color generateRandomColor() {
        Random rand = new Random();
        // Генеруємо насичені, темні кольори для гарного контрасту
        return Color.getHSBColor(rand.nextFloat(), 1.0f, 0.7f);
    }

    // Метод для малювання сітки
    private void drawGrid(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(240, 240, 240)); // Дуже світлий сірий
        g2.setStroke(new BasicStroke(1));
        int gridSize = 50; // Крок сітки

        for (int x = 0; x <= w; x += gridSize) {
            g2.drawLine(x, 0, x, h);
            g2.drawString(String.valueOf(x), x + 2, 12); // Цифри координат
        }
        for (int y = 0; y <= h; y += gridSize) {
            g2.drawLine(0, y, w, y);
            g2.drawString(String.valueOf(y), 2, y - 2);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Малюємо координатну сітку
        drawGrid(g2d, getWidth(), getHeight());

        // 2. Малюємо прямокутники (напівпрозорі)
        g2d.setStroke(new BasicStroke(1));
        for (Rectangle rect : allRectangles) {
            // Заливка
            g2d.setColor(new Color(220, 220, 220, 100));
            g2d.fillRect(rect.getX1(), rect.getY1(),
                    rect.getX2() - rect.getX1(), rect.getY2() - rect.getY1());

            // Рамка
            g2d.setColor(Color.GRAY);
            g2d.drawRect(rect.getX1(), rect.getY1(),
                    rect.getX2() - rect.getX1(), rect.getY2() - rect.getY1());
        }

        // 3. Малюємо контури груп
        if (contourVisible) {
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < groupContours.size(); i++) {
                Shape contour = groupContours.get(i);
                Color color = groupColors.get(i);

                g2d.setColor(color);
                g2d.draw(contour);

                // Легка кольорова підсвітка всередині групи
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2d.fill(contour);
            }
        }
    }
}