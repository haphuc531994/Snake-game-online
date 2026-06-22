package Snake_game;
import java.awt.*;
import java.util.ArrayList;

public class Visuals {
    private static int cell = 30;
    private int myId = -1;

    public enum drawType {
        SNAKE, HEAD, FOOD, SPECIAL_FOOD, HUD, TIME_BAR, GRID, NONE
    }

    public void setMyId(int myId) {
        this.myId = myId;
    }

    public void draw(drawType type, Graphics g, GameData data) {
        if (data == null) return;
        switch (type) {
            case SNAKE:
                for (Snake snake : data.players) {
                    if (!snake.getDead()) drawSnake(g, snake);
                }
                break;
            case HEAD:
                for (Snake snake : data.players) {
                    if (!snake.getDead() && !snake.getBody().isEmpty())
                        drawSnakeHead(g, snake, snake.getBody().get(0), data.nearFood(snake));
                }
                drawEndMenu(g, data);
                if (data.isWaiting) {
                    drawWaitScreen(g, data);
                }
                break;
            case FOOD:
                drawFood(g, data.food);
                break;
            case SPECIAL_FOOD:
                for (SpecialFood spFood : data.droppedFoods) {
                    drawSpecialFood(g, spFood);
                }
                break;
            case HUD:
                drawHUD(g, data);
                drawScoreboard(g, data);
                break;
            case GRID:
                drawGrid(g);
                break;
            default:
                break;
        }
    }

    private void drawScoreboard(Graphics g, GameData data) {
        Snake mySnake = data.getPlayerById(myId);
        if (mySnake != null) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString(mySnake.getName() + " - score: " + mySnake.getScore(), 520, 80);
        }
    }

    private void drawSnake(Graphics g, Snake snake) {
        ArrayList<Point> body = snake.getBody();
        boolean isMe = (snake.getId() == myId);

        for(int i = 0; i < body.size(); i++) {
            if (isMe) {
                g.setColor(new Color(255, 255, 255, Math.max(0, 255 - (i * (255 - 50) / body.size()))));
            } else {
                g.setColor(new Color(0, 200, 255, Math.max(0, 255 - (i * (255 - 50) / body.size()))));
            }
            if (i != 0) {
                g.fillRoundRect(body.get(i).x, body.get(i).y, cell, cell, 20, 20);
            }
        }
    }

    private void drawSnakeHead(Graphics g, Snake snake, Point head, boolean nearFood) {
        boolean isMe = (snake.getId() == myId);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(snake.getName());
        g.drawString(snake.getName(), head.x + (cell - textWidth) / 2, head.y - 5);

        if (isMe) g.setColor(Color.WHITE);
        else g.setColor(new Color(0, 200, 255));

        g.fillRoundRect(head.x, head.y, cell, cell, 20, 20);

        if(snake.getDy() == -1) {
            g.setColor(Color.BLACK);
            g.fillOval(head.x+3,head.y+3,10,10);
            g.fillOval(head.x+17,head.y+3,10,10);
            if(nearFood) {
                g.setColor(Color.red);
                g.fillPolygon(new int[]{head.x+15, head.x+10, head.x+20}, new int[]{head.y, head.y-15, head.y-15}, 3);
            }
        }
        else if(snake.getDy() == 1) {
            g.setColor(Color.BLACK);
            g.fillOval(head.x+3,head.y+17,10,10);
            g.fillOval(head.x+17,head.y+17,10,10);
            if(nearFood) {
                g.setColor(Color.red);
                g.fillPolygon(new int[]{head.x+15, head.x+10, head.x+20}, new int[]{head.y+cell, head.y+45, head.y+45}, 3);
            }
        }
        else if(snake.getDx() == 1) {
            g.setColor(Color.BLACK);
            g.fillOval(head.x+17,head.y+3,10,10);
            g.fillOval(head.x+17,head.y+17,10,10);
            if(nearFood) {
                g.setColor(Color.red);
                g.fillPolygon(new int[]{head.x+cell, head.x+cell+15, head.x+cell+15}, new int[]{head.y+15, head.y+10, head.y+20}, 3);
            }
        }
        else if(snake.getDx() == -1) {
            g.setColor(Color.BLACK);
            g.fillOval(head.x+3,head.y+17,10,10);
            g.fillOval(head.x+3,head.y+3,10,10);
            if(nearFood) {
                g.setColor(Color.red);
                g.fillPolygon(new int[]{head.x, head.x-15, head.x-15}, new int[]{head.y+15, head.y+10, head.y+20}, 3);
            }
        }
    }

    private void drawEndMenu(Graphics g, GameData data) {
        Snake mySnake = data.getPlayerById(myId);

        if (data.isGameOver()) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, 600, 600);

            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 42));

            String winText = data.getWinnerName().toUpperCase() + " WINS!";
            if (data.getWinnerId() == myId) {
                winText = "VICTORY! YOU WIN";
            }

            FontMetrics fm = g.getFontMetrics();
            int winTextWidth = fm.stringWidth(winText);
            g.drawString(winText, (600 - winTextWidth) / 2, 280);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("PRESS 'SPACE' TO RESTART MATCH", 140, 350);
        }
        else if (mySnake != null && mySnake.getDead()) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, 600, 600);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("GAME OVER", 160, 300);

            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("SPECTATING OTHER PLAYERS...", 165, 350);
        }
    }

    private void drawFood(Graphics g, Food food) {
        g.setColor(Color.GREEN);
        g.fillRoundRect(food.getX()*cell, food.getY()*cell, cell, cell, 20, 20);
    }

    private void drawSpecialFood(Graphics g, SpecialFood spFood) {
        g.setColor(Color.RED);
        g.fillRoundRect(spFood.getX()*cell, spFood.getY()*cell, cell, cell, 20, 20);
    }

    private void drawHUD(Graphics g, GameData data) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        g.drawString("SNAKE GAME", 250 , 50);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("PLAYERS ALIVE: " + data.getAliveCount(), 100 , 80);

        if (data.isAutoFoodActive) {
            drawTimeBar(g, data.timeBarWidth, 30);
        }
    }

    public void drawTimeBar(Graphics g, int width, int height) {
        g.setColor(Color.red);
        g.fillRect(100, 700, width, height);
    }

    private void drawGrid(Graphics g) {
        for (int i = 0; i < 20; i++) {
            g.setColor(new Color(50, 50, 50));
            g.drawLine(0, i*cell, 600, i*cell);
            g.drawLine(i*cell, 0, i*cell, 600);
        }
    }

    private void drawWaitScreen(Graphics g, GameData data) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, 600, 600);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 42));
        FontMetrics fm = g.getFontMetrics();
        String title = "FINDING PLAYERS...";
        g.drawString(title, (600 - fm.stringWidth(title)) / 2, 280);

        g.setFont(new Font("Arial", Font.BOLD, 18));
        String countText = "Players connected: " + data.players.size() + " / 2";
        g.drawString(countText, (600 - fm.stringWidth(countText)) / 2, 330);
    }
}