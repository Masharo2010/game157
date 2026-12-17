package game;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    public static final String MENU = "menu";
    public static final String ROOM = "room";
    public static final String CUPBOARD = "cupboard";
    public static final String POTION = "potion";

    private final CardLayout layout = new CardLayout();
    private final JPanel cards = new JPanel(layout);

    public GameWindow() {
        super("Магическое зелье");
        cards.setPreferredSize(new Dimension(1280, 904));

        cards.add(new Menu(this), MENU);      // the first card is shown first
        cards.add(new RoomScreen(this), ROOM);
        cards.add(new Cupboard(this), CUPBOARD);
        cards.add(potionScreen(), POTION);

        setContentPane(cards);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    public void showScreen(String name) {
        layout.show(cards, name);
    }

    // PotionGame is 1024x700, so centre it and add a back button
    private JPanel potionScreen() {
        JButton back = new JButton("← в комнату");
        back.addActionListener(e -> showScreen(ROOM));

        JPanel center = new JPanel(new GridBagLayout());
        center.add(new PotionGame());

        JPanel screen = new JPanel(new BorderLayout());
        screen.add(back, BorderLayout.NORTH);
        screen.add(center, BorderLayout.CENTER);
        return screen;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}
