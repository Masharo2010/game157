package game;

import java.awt.event.MouseEvent;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Menu extends JPanel {
    public BufferedImage bg, button_start, button_setting, button_exit;
    private final GameWindow window;

    MouseListener ml = new MouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {

            if (new Rectangle(475, 450, 402, 345).contains(e.getPoint())) {
                window.showScreen(GameWindow.ROOM);
            }

//            if (e.getPoint().x > 475 && e.getPoint().x < 575 && e.getPoint().y > 450 && e.getPoint().y < 525) {
////                new test2();
//                System.out.println("start");
//            }

            if (e.getPoint().x > 30 && e.getPoint().x < 100 && e.getPoint().y > 50 && e.getPoint().y < 150) {
                System.out.println("exit");
                System.exit(0);
            }
        }

        @Override
        public void mousePressed(MouseEvent e) { }
        @Override
        public void mouseReleased(MouseEvent e) { }
        @Override
        public void mouseEntered(MouseEvent e) { }
        @Override
        public void mouseExited(MouseEvent e) { }
    };

    public Menu(GameWindow window) {
        this.window = window;
        try {
            bg = ImageIO.read(new File("src/main/resources/pictures/background.png"));
            button_start = ImageIO.read(new File("src/main/resources/pictures/start.png"));
            button_setting = ImageIO.read(new File("src/main/resources/pictures/settings.png"));
            button_exit = ImageIO.read(new File("src/main/resources/pictures/button.png"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

//        setSize(1280, 904);
//        setVisible(true);
//        setTitle("game");
        addMouseListener(ml);
    }

    public void paint(Graphics g) {
        super.paint(g);
        g.drawImage(bg, 0, 0, this);
        g.drawImage(button_start, 475, 450, this);
        g.drawImage(button_setting, 1145, 50, this);
        g.drawImage(button_exit, 0, 50, this);
    }

}
