package Snake_game;

import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;

public class Snake implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;

    private ArrayList<Point> body = new ArrayList<>();
    private ArrayList<Point> inputQueue = new ArrayList<>();

    private int dx = 0;
    private int dy = -1;
    private int speed = 3;
    private int size = 30;
    private int pointEat = 0;
    private int score = 0;
    private boolean isDead = false;

    public Snake(int id, String name, int startX, int startY) {
        this.id = id;
        this.name = name;
        for(int i = 0; i < 15 ; i++) {
            body.add(new Point(startX, startY + i * speed));
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public synchronized ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    public int getDx() {
        return dx;
    }
    public int getDy() {
        return dy;
    }

    public void setDead(boolean dead) {
        isDead = dead;
    }
    public boolean getDead() {
        return isDead;
    }
    public int getScore() {
        return score;
    }

    public synchronized void setDirection(int keyDx, int keyDy) {
        if (inputQueue.size() >= 2) return;
        int lastDx = dx;
        int lastDy = dy;

        if (!inputQueue.isEmpty()) {
            lastDx = inputQueue.getLast().x;
            lastDy = inputQueue.getLast().y;
        }

        if (keyDx == lastDx && keyDy == lastDy) return;
        if (!(lastDx == 0 && lastDy == 0)) {
            if (keyDx == -lastDx && keyDy == -lastDy) return;
        }

        inputQueue.add(new Point(keyDx, keyDy));
    }

    private synchronized void inputProcess() {
        if (body.isEmpty()) return;
        Point head = body.getFirst();
        if (head.x % size != 0 || head.y % size != 0) return;

        while (!inputQueue.isEmpty()) {
            Point key = inputQueue.getFirst();
            if(key.x == -dx && key.y == -dy) {
                inputQueue.remove(0);
                continue;
            }
            dx = key.x;
            dy = key.y;
            inputQueue.remove(0);
            break;
        }
    }

    public synchronized void move() {
        if(!isDead) {
            inputProcess();
            if (body.isEmpty()) return;
            Point head = body.getFirst();
            Point newHead = new Point(head.x + (dx*speed), head.y +(dy*speed));

            if(newHead.x > 597) newHead.x = 0;
            else if(newHead.x < 0) newHead.x = 597;
            else if(newHead.y < 0) newHead.y = 597;
            else if(newHead.y > 597) newHead.y = 0;

            body.add(0, newHead);

            if(pointEat > 0) pointEat--;
            else body.remove(body.getLast());
        }
    }

    public synchronized void update(int point) {
        pointEat += point;
        if (point == 7) {
            score += 1;
        } else if (point == 15) {
            score += 5;
        } else {
            score += point;
        }
    }
}