package main.java.game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Kettle extends JPanel {

    // --- НАСТРОЙКИ РАЗМЕРОВ ОКНА ---
    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;

    // --- НАСТРОЙКИ ОБЛАСТИ КОТЛА (ЗОНА СРАБАТЫВАНИЯ) ---
    // Задайте свои координаты X, Y, ширину и высоту области
    private final Rectangle targetZone = new Rectangle(320, 420, 260, 150);

    // --- ФОНОВАЯ КАРТИНКА ---
    private BufferedImage backgroundImage;

    // --- ПЕРЕМЕННЫЕ ДЛЯ ЦВЕТОВ В ЛЕВОМ ВЕРХНЕМ УГЛУ ---
    private Color color1;
    private Color color2;
    private Color mixedColor;

    // --- ПЕРЕТАСКИВАЕМЫЕ ПРЕДМЕТЫ (3 ШТУКИ) ---
    private final List<DraggableItem> items = new ArrayList<>();
    private DraggableItem selectedItem = null;
    private int dragOffsetX, dragOffsetY;

    // Массив для хранения 9 картинок
    private final BufferedImage[] allImages = new BufferedImage[9];

    public Kettle() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        loadResources();
        generateRandomColors();
        initItems();
        setupMouseListeners();
    }

    // 1. ЗАГРУЗКА КАРТИНОК
    private void loadResources() {
        try {
            // Укажите путь к вашей фоновой картинке
            backgroundImage = ImageIO.read(new File("images/background.png"));

            // Загружаем 9 картинок для предметов (по 3 на каждый из 3 предметов)
            for (int i = 0; i < 9; i++) {
                allImages[i] = ImageIO.read(new File("images/item_" + (i + 1) + ".png"));
            }
        } catch (IOException e) {
            System.out.println("Картинки не найдены, используются цветные заглушки. Ошибка: " + e.getMessage());
        }
    }

    // 2. НАСТРОЙКА КООРДИНАТ 3 КАРТИНОК НАВЕРХУ
    private void initItems() {
        // Предмет 1: начальные X=200, Y=50, ширина=80, высота=100. Использует картинки 0, 1, 2
        items.add(new DraggableItem(200, 50, 80, 100, allImages[0], allImages[1], allImages[2], Color.RED));

        // Предмет 2: начальные X=410, Y=50, ширина=80, высота=100. Использует картинки 3, 4, 5
        items.add(new DraggableItem(410, 50, 80, 100, allImages[3], allImages[4], allImages[5], Color.BLUE));

        // Предмет 3: начальные X=620, Y=50, ширина=80, высота=100. Использует картинки 6, 7, 8
        items.add(new DraggableItem(620, 50, 80, 100, allImages[6], allImages[7], allImages[8], Color.YELLOW));
    }

    // 3. ГЕНЕРАЦИЯ СЛУЧАЙНЫХ ЦВЕТОВ И ИХ СМЕСИ
    public void generateRandomColors() {
        Color[] palette = {
                new Color(255, 50, 50),   // Красный
                new Color(50, 100, 255),  // Синий
                new Color(255, 220, 50),  // Жёлтый
                new Color(255, 255, 255), // Белый
                new Color(50, 200, 80)    // Зелёный
        };
        Random rand = new Random();
        color1 = palette[rand.nextInt(palette.length)];
        color2 = palette[rand.nextInt(palette.length)];

        // Смешивание двух цветов (среднее значение RGB)
        int r = (color1.getRed() + color2.getRed()) / 2;
        int g = (color1.getGreen() + color2.getGreen()) / 2;
        int b = (color1.getBlue() + color2.getBlue()) / 2;
        mixedColor = new Color(r, g, b);
    }

    // 4. УПРАВЛЕНИЕ МЫШЬЮ
    private void setupMouseListeners() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Проверяем с конца списка, чтобы брать верхний объект
                for (int i = items.size() - 1; i >= 0; i--) {
                    DraggableItem item = items.get(i);
                    if (item.getBounds().contains(e.getPoint())) {
                        selectedItem = item;
                        dragOffsetX = e.getX() - item.x;
                        dragOffsetY = e.getY() - item.y;
                        break;
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (selectedItem != null) {
                    selectedItem.x = e.getX() - dragOffsetX;
                    selectedItem.y = e.getY() - dragOffsetY;

                    // Проверка пересечения с заданной областью (котлом)
                    if (selectedItem.getBounds().intersects(targetZone)) {
                        selectedItem.state = 1; // Картинка меняется при наведении на область
                    } else if (selectedItem.state == 1) {
                        selectedItem.state = 0; // Возвращается обратно, если увели
                    }
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (selectedItem != null) {
                    // Если отпустили предмет прямо над котлом — переключаем на 3-ю картинку (состояние 2)
                    if (selectedItem.getBounds().intersects(targetZone)) {
                        selectedItem.state = 2;
                    }
                    selectedItem = null;
                    repaint();
                }
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    // 5. ОТРИСОВКА ВСЕХ ЭЛЕМЕНТОВ НА ЭКРАНЕ
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Рисуем фон
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, WIDTH, HEIGHT, null);
        } else {
            g2d.setColor(new Color(45, 25, 65)); // Тёмно-фиолетовый фон, если нет картинки
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
        }

        // Подсветка целевой области (котла) — можно закомментировать, когда настроите координаты
        g2d.setColor(new Color(255, 255, 255, 60));
        g2d.fill(targetZone);
        g2d.setColor(Color.WHITE);
        g2d.draw(targetZone);

        // Рисуем формулу цветов в левом верхнем углу
        drawColorRecipe(g2d);

        // Рисуем 3 перетаскиваемые картинки
        for (DraggableItem item : items) {
            item.draw(g2d);
        }
    }

    private void drawColorRecipe(Graphics2D g2d) {
        int circleSize = 40;
        int startX = 25;
        int startY = 25;

        // Кружок 1
        drawCircle(g2d, startX, startY, circleSize, color1);

        // Знак "+"
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 28));
        g2d.drawString("+", startX + 50, startY + 30);

        // Кружок 2
        drawCircle(g2d, startX + 80, startY, circleSize, color2);

        // Знак "="
        g2d.drawString("=", startX + 130, startY + 30);

        // Кружок 3 (смесь)
        drawCircle(g2d, startX + 160, startY, circleSize, mixedColor);
    }

    private void drawCircle(Graphics2D g2d, int x, int y, int size, Color color) {
        g2d.setColor(color);
        g2d.fillOval(x, y, size, size);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x, y, size, size);
    }

    // --- ВНУТРЕННИЙ КЛАСС ДЛЯ ПЕРЕТАСКИВАЕМОЙ КАРТИНКИ ---
    private static class DraggableItem {
        int x, y, width, height;
        BufferedImage imgDefault, imgHover, imgUsed;
        Color fallbackColor;
        int state = 0; // 0 - обычная, 1 - при наведении на область, 2 - после отпускания в области

        public DraggableItem(int x, int y, int width, int height,
                             BufferedImage imgDefault, BufferedImage imgHover, BufferedImage imgUsed,
                             Color fallbackColor) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.imgDefault = imgDefault;
            this.imgHover = imgHover;
            this.imgUsed = imgUsed;
            this.fallbackColor = fallbackColor;
        }

        public Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }

        public void draw(Graphics2D g2d) {
            BufferedImage currentImg = switch (state) {
                case 1 -> imgHover;
                case 2 -> imgUsed;
                default -> imgDefault;
            };

            if (currentImg != null) {
                g2d.drawImage(currentImg, x, y, width, height, null);
            } else {
                // Заглушка, если картинки ещё не добавлены в папку
                g2d.setColor(fallbackColor);
                if (state == 1) g2d.setColor(fallbackColor.brighter());
                if (state == 2) g2d.setColor(Color.GRAY);
                g2d.fillRoundRect(x, y, width, height, 15, 15);
                g2d.setColor(Color.WHITE);
                g2d.drawString("Кадр " + (state + 1), x + 15, y + height / 2);
            }
        }
    }

    // --- ЗАПУСК ОКНА ---
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Магическое зелье");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            Kettle gamePanel = new Kettle();
            frame.add(gamePanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
