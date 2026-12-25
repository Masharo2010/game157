package game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class RoomScreen extends JPanel {
    // Estimated from the picture, adjust if needed
    private final Rectangle home = new Rectangle(1210, 5, 70, 70);
    private final Rectangle cupboard = new Rectangle(340, 110, 290, 450);
    private final Rectangle cauldron = new Rectangle(684, 370, 366, 386);
    private final BufferedImage bg;

    public RoomScreen(GameWindow window) {
        try {
            bg = ImageIO.read(new File("src/main/resources/pictures/room_2.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (home.contains(p)) window.showScreen(GameWindow.MENU);
                else if (cauldron.contains(p)) window.showScreen(GameWindow.POTION);
                else if (cupboard.contains(p)) window.showScreen(GameWindow.CUPBOARD);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(bg, 0, 0, getWidth(), getHeight(), null); // scaled to fit
    }
}
