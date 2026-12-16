package main.java.game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PotionGame extends JPanel {

    private static final int WIDTH = 1024;
    private static final int HEIGHT = 700;

    // --- ЗОНА КОТЛА (ГДЕ СРАБАТЫВАЕТ НАВЕДЕНИЕ И СМЕШИВАНИЕ) ---
    private final Rectangle cauldronZone = new Rectangle(150, 380, 650, 200);

    // --- КНОПКИ ИНТЕРФЕЙСА ---
    private final Ellipse2D soundButton = new Ellipse2D.Double(460, 65, 85, 75);
    private final Ellipse2D nextButton = new Ellipse2D.Double(750, 40, 210, 95);
    private boolean isMuted = false;

    // --- КАРТИНКИ (ЕСЛИ БУДЕТЕ ПОДКЛЮЧАТЬ СВОИ ФАЙЛЫ) ---
    private BufferedImage backgroundImage;
    private final BufferedImage[] allImages = new BufferedImage[9];

    // --- ТЁМНЫЕ ЦВЕТА КАК НА КАРТИНКЕ ---
    private final Color darkYellow = new Color(195, 155, 25); // Приглушённый золотисто-охристый
    private final Color darkRed = new Color(145, 22, 48);     // Глубокий бордовый/винный
    private final Color darkBlue = new Color(26, 68, 128);    // Тёмный берлинский лазурный

    // --- ЦВЕТА РЕЦЕПТА И КОТЛА ---
    private Color recipeColor1;
    private Color recipeColor2;
    private Color recipeMixedColor;

    private Color cauldronLiquidColor = new Color(18, 68, 42); // Глубокий тёмно-изумрудный цвет в котле
    private final List<Color> addedColors = new ArrayList<>();

    // --- 3 КОЛБЫ НАВЕРХУ ---
    private final List<PotionBottle> bottles = new ArrayList<>();
    private PotionBottle selectedBottle = null;
    private int dragOffsetX, dragOffsetY;

    public PotionGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        loadResources();
        generateNewRecipe();
        initBottles();
        setupMouseListeners();
    }

    // 1. ЗАГРУЗКА ВАШИХ КАРТИНОК
    private void loadResources() {
        try {
            File bgFile = new File("images/background.png");
            if (bgFile.exists()) {
                backgroundImage = ImageIO.read(bgFile);
            }
            for (int i = 0; i < 9; i++) {
                File itemFile = new File("images/item_" + (i + 1) + ".png");
                if (itemFile.exists()) {
                    allImages[i] = ImageIO.read(itemFile);
                }
            }
        } catch (IOException e) {
            System.out.println("Используется встроенная тёмная графика.");
        }
    }

    // 2. НАСТРОЙКА КООРДИНАТ 3 КОЛБ ПОД ТАБЛИЧКОЙ
    private void initBottles() {
        bottles.add(new PotionBottle(145, 185, 85, 115, darkYellow,
                allImages[0], allImages[1], allImages[2]));

        bottles.add(new PotionBottle(285, 195, 85, 115, darkRed,
                allImages[3], allImages[4], allImages[5]));

        bottles.add(new PotionBottle(425, 200, 85, 115, darkBlue,
                allImages[6], allImages[7], allImages[8]));
    }

    // 3. ГЕНЕРАЦИЯ СЛУЧАЙНОГО РЕЦЕПТА
    public void generateNewRecipe() {
        Color[] baseColors = {darkYellow, darkRed, darkBlue};

        Random rand = new Random();
        recipeColor1 = baseColors[rand.nextInt(baseColors.length)];
        recipeColor2 = baseColors[rand.nextInt(baseColors.length)];
        recipeMixedColor = mixColors(recipeColor1, recipeColor2);

        // Сброс котла и колб
        addedColors.clear();
        cauldronLiquidColor = new Color(18, 68, 42);
        for (PotionBottle b : bottles) {
            b.resetPosition();
            b.state = 0;
        }
    }

    // Смешивание базовых красок в тёмной палитре
    private Color mixColors(Color c1, Color c2) {
        if (c1.equals(c2)) return c1;
        boolean hasRed = c1.equals(darkRed) || c2.equals(darkRed);
        boolean hasYellow = c1.equals(darkYellow) || c2.equals(darkYellow);
        boolean hasBlue = c1.equals(darkBlue) || c2.equals(darkBlue);

        if (hasRed && hasBlue) return new Color(75, 18, 82);     // Тёмно-сливовый / фиолетовый
        if (hasRed && hasYellow) return new Color(175, 75, 20);  // Тёмно-терракотовый / оранжевый
        if (hasYellow && hasBlue) return new Color(22, 95, 55);  // Глубокий хвойный / зелёный
        return c1;
    }

    // 4. УПРАВЛЕНИЕ МЫШЬЮ
    private void setupMouseListeners() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();

                // Клик по кнопке звука
                if (soundButton.contains(p)) {
                    isMuted = !isMuted;
                    repaint();
                    return;
                }

                // Клик по стрелке "Дальше" (обновляет рецепт)
                if (nextButton.contains(p)) {
                    generateNewRecipe();
                    repaint();
                    return;
                }

                // Захват колбы мышкой
                for (int i = bottles.size() - 1; i >= 0; i--) {
                    PotionBottle b = bottles.get(i);
                    if (b.getBounds().contains(p)) {
                        selectedBottle = b;
                        dragOffsetX = e.getX() - b.x;
                        dragOffsetY = e.getY() - b.y;
                        break;
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (selectedBottle != null) {
                    selectedBottle.x = e.getX() - dragOffsetX;
                    selectedBottle.y = e.getY() - dragOffsetY;

                    if (selectedBottle.getBounds().intersects(cauldronZone)) {
                        selectedBottle.state = 1;
                    } else {
                        selectedBottle.state = 0;
                    }
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (selectedBottle != null) {
                    if (selectedBottle.getBounds().intersects(cauldronZone)) {
                        selectedBottle.state = 2;
                        addColorToCauldron(selectedBottle.color);
                    }
                    selectedBottle.resetPosition();
                    selectedBottle = null;
                    repaint();
                }
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private void addColorToCauldron(Color newColor) {
        if (addedColors.size() >= 2) {
            addedColors.clear();
        }
        addedColors.add(newColor);
        if (addedColors.size() == 1) {
            cauldronLiquidColor = addedColors.get(0);
        } else {
            cauldronLiquidColor = mixColors(addedColors.get(0), addedColors.get(1));
        }
    }

    // 5. ОТРИСОВКА СЦЕНЫ В ТЁМНЫХ ЦВЕТАХ КАК НА ФОТО
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Фон (приглушённый серо-терракотовый интерьер как на рисунке)
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, WIDTH, HEIGHT, null);
        } else {
            // Приглушённая серая стена
            g2d.setColor(new Color(128, 122, 124));
            g2d.fillRect(0, 0, WIDTH, 480);
            // Терракотовый пол
            g2d.setColor(new Color(156, 102, 86));
            g2d.fillRect(0, 480, WIDTH, HEIGHT - 480);
            // Бордовый ковёр под котлом
            g2d.setColor(new Color(125, 24, 52));
            g2d.fillOval(110, 490, 740, 195);
            g2d.setColor(new Color(85, 15, 35));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(110, 490, 740, 195);
        }

        drawRecipeBoard(g2d);
        drawSoundButton(g2d);
        drawNextArrowButton(g2d);
        drawCauldron(g2d);

        for (PotionBottle b : bottles) {
            b.draw(g2d);
        }
    }

    // Табличка с формулой в левом верхнем углу (древесно-терракотовая)
    private void drawRecipeBoard(Graphics2D g2d) {
        g2d.setColor(new Color(135, 95, 78));
        g2d.fillRoundRect(35, 35, 405, 130, 15, 15);
        g2d.setColor(new Color(65, 42, 35));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(35, 35, 405, 130, 15, 15);

        int size = 65;
        int y = 68;

        drawColorCircle(g2d, 70, y, size, recipeColor1);

        g2d.setColor(new Color(40, 25, 22));
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        g2d.drawString("+", 148, y + 45);

        drawColorCircle(g2d, 185, y, size, recipeColor2);

        g2d.drawString("=", 265, y + 45);

        drawColorCircle(g2d, 305, y, size, recipeMixedColor);
    }

    private void drawColorCircle(Graphics2D g2d, int x, int y, int size, Color c) {
        g2d.setColor(c);
        g2d.fillOval(x, y, size, size);
        // Мягкий приглушённый блик
        g2d.setColor(new Color(255, 255, 255, 55));
        g2d.fillOval(x + 12, y + 10, size / 3, size / 4);
        // Тёмная обводка
        g2d.setColor(new Color(40, 25, 25));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(x, y, size, size);
    }

    // Круглая кнопка звука (тёмно-сливовая)
    private void drawSoundButton(Graphics2D g2d) {
        g2d.setColor(new Color(72, 24, 52));
        g2d.fill(soundButton);
        g2d.setColor(new Color(38, 12, 28));
        g2d.setStroke(new BasicStroke(3));
        g2d.draw(soundButton);

        g2d.setColor(new Color(215, 200, 205));
        int[] xPoints = {480, 495, 512, 512, 495, 480};
        int[] yPoints = {95, 95, 82, 122, 109, 109};

        g2d.fillPolygon(xPoints, yPoints, 6);
        if (!isMuted) {
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawArc(512, 92, 10, 20, -60, 120);
            g2d.drawArc(516, 86, 16, 32, -60, 120);
        } else {
            g2d.setColor(new Color(185, 55, 65));
            g2d.setStroke(new BasicStroke(4));
            g2d.drawLine(518, 92, 534, 112);
            g2d.drawLine(534, 92, 518, 112);
        }
    }
    // Овальная кнопка со стрелкой в правом верхнем углу (тёмно-бордовая)
    private void drawNextArrowButton(Graphics2D g2d) {
        g2d.setColor(new Color(115, 24, 50));
        g2d.fill(nextButton);
        g2d.setColor(new Color(55, 10, 25));
        g2d.setStroke(new BasicStroke(4));
        g2d.draw(nextButton);
        g2d.setColor(new Color(220, 195, 200));
        int[] ax = {795, 865, 865, 915, 865, 865, 795};
        int[] ay = {78, 78, 62, 88, 114, 98, 98};
        g2d.fillPolygon(ax, ay, 7);
    }
    // Большой тёмно-бордовый котёл с зельем и ложкой внизу
    private void drawCauldron(Graphics2D g2d) {
// Тёмно-сливовый/бордовый корпус котла как на фото
        g2d.setColor(new Color(74, 10, 52));
        Path2D body = new Path2D.Double();
        body.moveTo(135, 420);
        body.lineTo(785, 420);
        body.lineTo(735, 620);
        body.quadTo(760, 670, 740, 700);
        body.lineTo(185, 700);
        body.quadTo(175, 660, 200, 620);
        body.closePath();
        g2d.fill(body);
        g2d.setColor(new Color(38, 5, 26));
        g2d.setStroke(new BasicStroke(4));
        g2d.draw(body);
// Верхний ободок котла
        g2d.setColor(new Color(88, 14, 62));
        g2d.fillOval(125, 385, 670, 115);
        g2d.setColor(new Color(38, 5, 26));
        g2d.drawOval(125, 385, 670, 115);
// Тёмная жидкость внутри котла
        g2d.setColor(cauldronLiquidColor);
        g2d.fillOval(155, 402, 610, 85);
// Приглушённые волны на поверхности зелья
        g2d.setColor(new Color(255, 255, 255, 45));
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawArc(260, 425, 180, 20, 190, 160);
        g2d.drawArc(410, 445, 190, 22, 185, 165);
// Деревянная ложка/палка терракотового оттенка
        g2d.setColor(new Color(165, 105, 82));
        int[] lx = {675, 715, 675, 648};
        int[] ly = {315, 320, 480, 478};
        g2d.fillPolygon(lx, ly, 4);
        g2d.setColor(new Color(85, 48, 36));
        g2d.drawPolygon(lx, ly, 4);
    }
    // --- КЛАСС ПЕРЕТАСКИВАЕМОЙ КОЛБЫ ---
    private static class PotionBottle {
        final int startX, startY;
        int x, y, width, height;
        final Color color;
        final BufferedImage imgDefault, imgHover, imgUsed;
        int state = 0;
        public PotionBottle(int x, int y, int width, int height, Color color,
                            BufferedImage imgDefault, BufferedImage imgHover, BufferedImage imgUsed) {
            this.startX = x;
            this.startY = y;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.color = color;
            this.imgDefault = imgDefault;
            this.imgHover = imgHover;
            this.imgUsed = imgUsed;
        }
        public void resetPosition() {
            this.x = startX;
            this.y = startY;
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
                return;
            }
            Graphics2D g = (Graphics2D) g2d.create();
            if (state == 1) {
                g.rotate(Math.toRadians(45), x + width / 2.0, y + height / 2.0);
            }
// Тело круглой колбы
            g.setColor(color);
            g.fillOval(x + 5, y + 38, width - 10, height - 42);
// Приглушённый блик на стекле
            g.setColor(new Color(255, 255, 255, 65));
            g.fillOval(x + 16, y + 50, 18, 25);
// Горлышко (приглушённый серо-голубой)
            g.setColor(new Color(185, 195, 205));
            int[] nx = {x + 15, x + width - 15, x + width - 25, x + 25};
            int[] ny = {y + 12, y + 12, y + 42, y + 42};
            g.fillPolygon(nx, ny, 4);
// Верхний овал горлышка
            g.setColor(new Color(210, 215, 220));
            g.fillOval(x + 15, y + 5, width - 30, 14);
// Тёмный контур всей колбы
            g.setColor(new Color(40, 25, 35));
            g.setStroke(new BasicStroke(2.5f));
            g.drawOval(x + 5, y + 38, width - 10, height - 42);
            g.drawPolygon(nx, ny, 4);
            g.drawOval(x + 15, y + 5, width - 30, 14);
// Струйка зелья при наклоне над котлом
            if (state == 1) {
                g.setColor(color);
                g.fillRect(x + width / 2 - 4, y - 35, 8, 40);
            }
            g.dispose();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Магическое зелье");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new PotionGame());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}


