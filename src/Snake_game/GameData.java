package Snake_game;
import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;

public class GameData implements Serializable {
    private static final long serialVersionUID = 1L;

    public ArrayList<Snake> players;
    public Food food;
    public ArrayList<SpecialFood> droppedFoods;

    private boolean isGameOver = false;
    private int winnerId = -1;
    private String winnerName = "";

    public boolean isAutoFoodActive = false;
    public int timeBarWidth = 0;
    public boolean isWaiting = true;

    public GameData() {
        this.players = new ArrayList<>();
        this.food = new Food();
        this.droppedFoods = new ArrayList<>();
    }

    public Snake getPlayerById(int id) {
        for (Snake snake : players) {
            if (snake.getId() == id) {
                return snake;
            }
        }
        return null;
    }

    public void resetMatch() {
        this.isGameOver = false;
        this.winnerId = -1;
        this.winnerName = "";
        this.droppedFoods.clear();
        this.food = new Food();
        for (int i = 0; i < players.size(); i++) {
            int id = players.get(i).getId();
            int startCoord = 150 + ((id * 60) % 300);
            String oldName = players.get(i).getName();
            players.set(i, new Snake(id, oldName, startCoord, startCoord));
        }
        if (players.size() < 2) {
            this.isWaiting = true;
        } else {
            this.isWaiting = false;
        }
    }

    public void addPlayer(Snake snake) {
        players.add(snake);
    }

    public int getAliveCount() {
        int count = 0;
        for (Snake snake : players) {
            if (!snake.getDead()) count++;
        }
        return count;
    }

    public boolean nearFood(Snake snake) {
        if (snake == null || snake.getBody().isEmpty() || snake.getDead()) return false;
        Point snakeHead = snake.getBody().get(0);

        double distanceNormal = snakeHead.distance(new Point(food.getX() * 30, food.getY() * 30));
        if (distanceNormal <= 120) return true;

        for(SpecialFood spFood : droppedFoods) {
            double distanceSpecial = snakeHead.distance(new Point(spFood.getX() * 30, spFood.getY() * 30));
            if (distanceSpecial <= 120) return true;
        }
        return false;
    }

    public boolean isGameOver() {
        return isGameOver;
    }
    public void setGameOver(boolean gameOver) {
        this.isGameOver = gameOver;
    }
    public int getWinnerId() {
        return winnerId;
    }
    public void setWinnerId(int winnerId) {
        this.winnerId = winnerId;
    }
    public String getWinnerName() {
        return winnerName;
    }
    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }
}