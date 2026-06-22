package Snake_game;
import java.awt.Point;
import java.io.*;
import java.net.*;
import java.util.Iterator;

public class GameServer {
    private static GameData data = new GameData();
    private static int playerCount = 0;

    private static SpecialFood activeAutoFood = null;
    private static long autoFoodExpireTime = 0;
    private static long nextAutoSpawnTime = System.currentTimeMillis() + 5000;

    public static void main(String[] args) {
        System.out.println("Server is running on port 12345...");

        Thread gameLoop = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    long now = System.currentTimeMillis();

                    synchronized (data) {
                        if (data.isWaiting) {
                            if (data.players.size() >= 2) {
                                data.isWaiting = false;
                                data.resetMatch();
                                nextAutoSpawnTime = now + 5000;
                            }
                        } else {
                            if (activeAutoFood == null) {
                                data.isAutoFoodActive = false;
                                if (now >= nextAutoSpawnTime) {
                                    activeAutoFood = new SpecialFood();
                                    if (activeAutoFood.getX() == data.food.getX() && activeAutoFood.getY() == data.food.getY()) {
                                        activeAutoFood.update(new java.util.ArrayList<>());
                                    }
                                    data.droppedFoods.add(activeAutoFood);
                                    autoFoodExpireTime = now + 5000;
                                }
                            } else {
                                data.isAutoFoodActive = true;
                                long spawnTime = autoFoodExpireTime - 5000;
                                long elapsed = now - spawnTime;
                                int widthToShrink = (int)(600 * elapsed / 5000);
                                data.timeBarWidth = Math.max(0, 600 - widthToShrink);

                                if (!data.droppedFoods.contains(activeAutoFood)) {
                                    activeAutoFood = null;
                                    nextAutoSpawnTime = now + (long)(Math.random() * 8000 + 7000);
                                }
                                else if (now >= autoFoodExpireTime) {
                                    data.droppedFoods.remove(activeAutoFood);
                                    activeAutoFood = null;
                                    nextAutoSpawnTime = now + (long)(Math.random() * 8000 + 7000);
                                }
                            }

                            if (!data.isGameOver() && data.players.size() > 0) {
                                for (Snake p1 : data.players) {
                                    if (p1.getDead()) continue;
                                    p1.move();

                                    if (p1.getBody().isEmpty()) continue;
                                    Point head = p1.getBody().get(0);

                                    if (head.x == data.food.getX() * 30 && head.y == data.food.getY() * 30) {
                                        p1.update(data.food.getPoint());
                                        data.food.update(p1.getBody());
                                    }

                                    Iterator<SpecialFood> it = data.droppedFoods.iterator();
                                    while(it.hasNext()) {
                                        SpecialFood sf = it.next();
                                        if (head.x == sf.getX() * 30 && head.y == sf.getY() * 30) {
                                            p1.update(sf.getPoint());
                                            it.remove();
                                        }
                                    }

                                    for (Snake p2 : data.players) {
                                        if (p1.getId() == p2.getId() || p2.getDead()) continue;
                                        for (Point part : p2.getBody()) {
                                            if (head.x == part.x && head.y == part.y) {
                                                p1.setDead(true);
                                                data.droppedFoods.add(new SpecialFood(head.x/30, head.y/30));
                                                break;
                                            }
                                        }
                                    }
                                }

                                if (data.players.size() > 1 && data.getAliveCount() <= 1) {
                                    data.setGameOver(true);
                                    for(Snake s : data.players) {
                                        if(!s.getDead()) {
                                            data.setWinnerId(s.getId());
                                            data.setWinnerName(s.getName());
                                            ScoreDAO.saveScore(s.getName(), s.getScore());
                                        }
                                    }
                                }
                            }
                        }
                    }
                    try { Thread.sleep(20); } catch (InterruptedException e) {}
                }
            }
        });
        gameLoop.start();

        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            while (true) {
                Socket socket = serverSocket.accept();
                playerCount++;
                int id = playerCount;
                new ClientHandler(socket, id).start();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private int id;

        public ClientHandler(Socket socket, int id) {
            this.socket = socket;
            this.id = id;
        }

        @Override
        public void run() {
            try {
                socket.setTcpNoDelay(true);
                socket.setSendBufferSize(32768);
                socket.setReceiveBufferSize(32768);

                ObjectOutputStream out = new ObjectOutputStream(
                        new BufferedOutputStream(socket.getOutputStream(), 32768)
                );

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String playerName = in.readLine();
                if (playerName == null || playerName.trim().isEmpty()) {
                    playerName = "Player " + id;
                }

                int startCoord = 150 + ((id * 60) % 300);
                Snake newSnake = new Snake(id, playerName, startCoord, startCoord);
                synchronized (data) {
                    data.addPlayer(newSnake);
                }
                System.out.println(playerName + " (ID: " + id + ") joined!");

                out.writeInt(id);
                out.flush();

                Thread broadcastThread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            while (true) {
                                synchronized (data) {
                                    out.reset();
                                    out.writeObject(data);
                                    out.flush();
                                }
                                Thread.sleep(30);
                            }
                        } catch (Exception e) {
                            System.out.println(e);
                        }
                    }
                });
                broadcastThread.start();

                String input;
                while ((input = in.readLine()) != null) {
                    synchronized (data) {
                        if (input.equals("RESTART")) {
                            if (data.isGameOver() || data.isWaiting) {
                                data.resetMatch();
                            }
                            continue;
                        }

                        Snake mySnake = data.getPlayerById(id);
                        if(mySnake == null || mySnake.getDead()) continue;

                        if (input.equals("UP")) mySnake.setDirection(0, -1);
                        if (input.equals("DOWN")) mySnake.setDirection(0, 1);
                        if (input.equals("LEFT")) mySnake.setDirection(-1, 0);
                        if (input.equals("RIGHT")) mySnake.setDirection(1, 0);
                    }
                }
            } catch (IOException e) {
                System.out.println("Player " + id + " disconnected.");
                synchronized (data) {
                    Snake s = data.getPlayerById(id);
                    if (s != null) data.players.remove(s);
                    if (data.players.size() < 2) {
                        data.isWaiting = true;
                    }
                }
            }
        }
    }
}