package Snake_game;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class GameClient {
    private static GameData data;

    public static void main(String[] args) {
        JFrame window = new JFrame("Snake Battle Royale");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);

        JPanel menuPanel = new JPanel();
        menuPanel.setPreferredSize(new Dimension(800, 900));
        menuPanel.setBackground(new Color(20, 20, 20));
        menuPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(20, 0, 20, 0);

        JLabel title = new JLabel("SNAKE BATTLE ROYALE");
        title.setForeground(Color.GREEN);
        title.setFont(new Font("Arial", Font.BOLD, 50));

        JButton playBtn = new JButton("Play");
        playBtn.setFont(new Font("Arial", Font.BOLD, 24));
        playBtn.setBackground(Color.WHITE);
        playBtn.setForeground(Color.BLACK);
        playBtn.setFocusPainted(false);
        playBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel leaderboardPanel = new JPanel();
        leaderboardPanel.setLayout(new BoxLayout(leaderboardPanel, BoxLayout.Y_AXIS));
        leaderboardPanel.setBackground(new Color(20, 20, 20));

        JLabel lbTitle = new JLabel("TOP 3");
        lbTitle.setForeground(Color.YELLOW);
        lbTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lbTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        leaderboardPanel.add(lbTitle);
        leaderboardPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        try {
            List<HighScore> topScores = ScoreDAO.getTop3Scores();
            if (topScores != null && !topScores.isEmpty()) {
                int rank = 1;
                for (HighScore hs : topScores) {
                    JLabel scoreLabel = new JLabel("#" + rank + " " + hs.getPlayerName() + " - " + hs.getScore() + " pts");
                    if (rank == 1) scoreLabel.setForeground(new Color(255, 215, 0));
                    else if (rank == 2) scoreLabel.setForeground(new Color(192, 192, 192));
                    else scoreLabel.setForeground(new Color(205, 127, 50));

                    scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
                    scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    leaderboardPanel.add(scoreLabel);
                    leaderboardPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                    rank++;
                }
            } else {
                JLabel emptyLabel = new JLabel("Empty");
                emptyLabel.setForeground(Color.GRAY);
                emptyLabel.setFont(new Font("Arial", Font.ITALIC, 16));
                emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                leaderboardPanel.add(emptyLabel);
            }
        } catch (Exception ex) {
            JLabel errLabel = new JLabel("Không thể kết nối Database");
            errLabel.setForeground(Color.RED);
            errLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            leaderboardPanel.add(errLabel);
        }

        gbc.gridy = 0; menuPanel.add(title, gbc);
        gbc.gridy = 1; menuPanel.add(playBtn, gbc);
        gbc.gridy = 2; menuPanel.add(leaderboardPanel, gbc);

        window.add(menuPanel);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);

        playBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String playerName = JOptionPane.showInputDialog(window, "Enter your name:", "Snake Battle Royale", JOptionPane.QUESTION_MESSAGE);
                if (playerName == null || playerName.trim().isEmpty()) {
                    playerName = "Player " + (int)(Math.random() * 100);
                }

                window.remove(menuPanel);
                window.setTitle("Snake Battle Royale - " + playerName);

                Visuals visual = new Visuals();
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

                window.revalidate();
                window.repaint();
                window.pack();
                window.setLocationRelativeTo(null);

                try {
                    Socket socket = new Socket("localhost", 12345);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                    out.println(playerName);

                    ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(socket.getInputStream()));
                    int myId = in.readInt();
                    visual.setMyId(myId);

                    Thread receiverThread = new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                while (true) {
                                    data = (GameData) in.readObject();
                                    canvas.repaint();
                                    gameWindow.repaint();
                                }
                            } catch (Exception ex) {
                                System.out.println("Error: " + ex.getMessage());
                                ex.printStackTrace();
                            }
                        }
                    });
                    receiverThread.start();

                    canvas.setFocusable(true);
                    canvas.requestFocus();
                    canvas.addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyPressed(KeyEvent keyEvent) {
                            int key = keyEvent.getKeyCode();
                            if(key == KeyEvent.VK_UP) out.println("UP");
                            if(key == KeyEvent.VK_DOWN) out.println("DOWN");
                            if(key == KeyEvent.VK_LEFT) out.println("LEFT");
                            if(key == KeyEvent.VK_RIGHT) out.println("RIGHT");
                            if(key == KeyEvent.VK_SPACE) out.println("RESTART");
                        }
                    });

                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(window, "Không thể kết nối tới Server. Vui lòng kiểm tra lại!");
                    System.exit(0);
                }
            }
        });
    }
}