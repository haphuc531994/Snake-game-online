package Snake_game;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

public class GameClient {
    private static GameData data;

    public static void main(String[] args) {
        String playerName = JOptionPane.showInputDialog(null, "Nhập tên người chơi:", "Snake Battle Royale", JOptionPane.QUESTION_MESSAGE);
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Anonymous " + (int)(Math.random() * 100);
        }

        Visuals visual = new Visuals();
        JFrame window = new JFrame("Snake Battle Royale - " + playerName);

        JPanel gameWindow = new JPanel(new GridBagLayout()) {
            @Override
            public Dimension getPreferredSize() { return new Dimension(800, 900); }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (data != null) visual.draw(Visuals.drawType.HUD, g, data);
            }
        };

        JPanel canvas = new JPanel() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(600, 600); }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (data != null) {
                    visual.draw(Visuals.drawType.GRID, g, data);
                    visual.draw(Visuals.drawType.FOOD, g, data);
                    visual.draw(Visuals.drawType.SPECIAL_FOOD, g, data);
                    visual.draw(Visuals.drawType.SNAKE, g, data);
                    visual.draw(Visuals.drawType.HEAD, g, data);
                }
            }
        };

        canvas.setBackground(new Color(20, 20, 20));
        gameWindow.setBackground(Color.black);
        canvas.setBorder(BorderFactory.createLineBorder(Color.white, 3));

        gameWindow.add(canvas, new GridBagConstraints());
        window.add(gameWindow);

        window.pack();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setVisible(true);

        try {
            Socket socket = new Socket("localhost", 12345);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            out.println(playerName);

            ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(socket.getInputStream()));
            int myId = in.readInt();
            visual.setMyId(myId);

            new Thread(() -> {
                try {
                    while (true) {
                        data = (GameData) in.readObject();
                        canvas.repaint();
                        gameWindow.repaint();
                    }
                } catch (Exception e) {
                    System.out.println("Mất kết nối với Server hoặc lỗi nhận dữ liệu.");
                }
            }).start();

            canvas.setFocusable(true);
            canvas.requestFocus();
            canvas.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int key = e.getKeyCode();
                    if(key == KeyEvent.VK_UP) out.println("UP");
                    if(key == KeyEvent.VK_DOWN) out.println("DOWN");
                    if(key == KeyEvent.VK_LEFT) out.println("LEFT");
                    if(key == KeyEvent.VK_RIGHT) out.println("RIGHT");
                    if(key == KeyEvent.VK_SPACE) out.println("RESTART");
                }
            });

        } catch (IOException e) {
            JOptionPane.showMessageDialog(window, "Không thể kết nối tới Server!");
            System.exit(0);
        }
    }
}