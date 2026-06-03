package Snake_game;
import java.awt.Point;
import java.io.Serializable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameData implements Serializable {
    private static final long serialVersionUID = 1L;

    public ConcurrentHashMap<Integer, Snake> players;
    public Food food;
    public CopyOnWriteArrayList<SpecialFood> droppedFoods;

    private boolean isGameOver = false;
    private int winnerId = -1;
    private String winnerName = ""; // BỔ SUNG: Tên người thắng cuộc

    public boolean isAutoFoodActive = false;
    public int timeBarWidth = 0;

    public GameData() {
        this.players = new ConcurrentHashMap<>();
        this.food = new Food();
        this.droppedFoods = new CopyOnWriteArrayList<>();
    }

    public void resetMatch() {
        this.isGameOver = false;
        this.winnerId = -1;
        this.winnerName = "";
        this.droppedFoods.clear();
        this.food = new Food();
        for (Integer id : players.keySet()) {
            int startCoord = 150 + ((id * 60) % 300);
            String oldName = players.get(id).getName();
            players.put(id, new Snake(id, oldName, startCoord, startCoord));
        }
    }

    public void addPlayer(int id, Snake snake) { players.put(id, snake); }

    public int getAliveCount() {
        int count = 0;
        for (Snake snake : players.values()) {
            if (!snake.getDead()) count++;
        }
        return count;
    }

    public boolean nearFood(Snake snake) {
        if (snake == null || snake.getBody().isEmpty() || snake.getDead()) return false;
        Point snakeHead = snake.getBody().getFirst();

        double distanceNormal = snakeHead.distance(new Point(food.getX() * 30, food.getY() * 30));
        if (distanceNormal <= 120) return true;

        for(SpecialFood spFood : droppedFoods) {
            double distanceSpecial = snakeHead.distance(new Point(spFood.getX() * 30, spFood.getY() * 30));
            if (distanceSpecial <= 120) return true;
        }
        return false;
    }

    public boolean isGameOver() { return isGameOver; }
    public void setGameOver(boolean gameOver) { this.isGameOver = gameOver; }
    public int getWinnerId() { return winnerId; }
    public void setWinnerId(int winnerId) { this.winnerId = winnerId; }
    public String getWinnerName() { return winnerName; }
    public void setWinnerName(String winnerName) { this.winnerName = winnerName; }
}