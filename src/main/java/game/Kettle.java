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


    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;


    private final Rectangle targetZone = new Rectangle(320, 420, 260, 150);


    private BufferedImage backgroundImage;


    private Color color1;
    private Color color2;
    private Color mixedColor;


    private final List<DraggableItem> items = new ArrayList<>();
    private DraggableItem selectedItem = null;
    private int dragOffsetX, dragOffsetY;


    private final BufferedImage[] allImages = new BufferedImage[9];

    public Kettle() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        loadResources();
        generateRandomColors();
        initItems();
        setupMouseListeners();
    }


    private void loadResources() {
        try {

            backgroundImage = ImageIO.read(new File("images/background.png"));


            for (int i = 0; i < 9; i++) {
                allImages[i] = ImageIO.read(new File("images/item_" + (i + 1) + ".png"));
            }
        } catch (IOException e) {
            System.out.println("Картинки не найдены, используются цветные заглушки. Ошибка: " + e.getMessage());
        }
    }


    private void initItems() {

        items.add(new DraggableItem(200, 50, 80, 100, allImages[0], allImages[1], allImages[2], Color.RED));


        items.add(new DraggableItem(410, 50, 80, 100, allImages[3], allImages[4], allImages[5], Color.BLUE));


        items.add(new DraggableItem(620, 50, 80, 100, allImages[6], allImages[7], allImages[8], Color.YELLOW));
    }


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


        int r = (color1.getRed() + color2.getRed()) / 2;
        int g = (color1.getGreen() + color2.getGreen()) / 2;
        int b = (color1.getBlue() + color2.getBlue()) / 2;
        mixedColor = new Color(r, g, b);
    }


    private void setupMouseListeners() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                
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


                    if (selectedItem.getBounds().intersects(targetZone)) {
                        selectedItem.state = 1;
                    } else if (selectedItem.state == 1) {
                        selectedItem.state = 0;
                    }
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (selectedItem != null) {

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


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);


        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, WIDTH, HEIGHT, null);
        } else {
            g2d.setColor(new Color(45, 25, 65));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
        }


        g2d.setColor(new Color(255, 255, 255, 60));
        g2d.fill(targetZone);
        g2d.setColor(Color.WHITE);
        g2d.draw(targetZone);


        drawColorRecipe(g2d);


        for (DraggableItem item : items) {
            item.draw(g2d);
        }
    }

    private void drawColorRecipe(Graphics2D g2d) {
        int circleSize = 40;
        int startX = 25;
        int startY = 25;


        drawCircle(g2d, startX, startY, circleSize, color1);


        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 28));
        g2d.drawString("+", startX + 50, startY + 30);


        drawCircle(g2d, startX + 80, startY, circleSize, color2);


        g2d.drawString("=", startX + 130, startY + 30);


        drawCircle(g2d, startX + 160, startY, circleSize, mixedColor);
    }

    private void drawCircle(Graphics2D g2d, int x, int y, int size, Color color) {
        g2d.setColor(color);
        g2d.fillOval(x, y, size, size);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x, y, size, size);
    }


    private static class DraggableItem {
        int x, y, width, height;
        BufferedImage imgDefault, imgHover, imgUsed;
        Color fallbackColor;
        int state = 0;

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

                g2d.setColor(fallbackColor);
                if (state == 1) g2d.setColor(fallbackColor.brighter());
                if (state == 2) g2d.setColor(Color.GRAY);
                g2d.fillRoundRect(x, y, width, height, 15, 15);
                g2d.setColor(Color.WHITE);
                g2d.drawString("Кадр " + (state + 1), x + 15, y + height / 2);
            }
        }
    }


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
