package sk.ukf.duckhunt;

import javafx.animation.AnimationTimer;

public class MyTimer extends AnimationTimer {
    private Game game;
    private long lastNanoTime;
    private boolean running;

    public MyTimer(Game game) {
        this.game = game;
    }

    @Override
    public void handle(long now) {
        if (running) game.update(now - lastNanoTime);
        lastNanoTime = now;
        try {
            Thread.sleep(10);
        } catch (Exception e)  {}

    }

    @Override
    public void start() {
        lastNanoTime = System.nanoTime();
        super.start();
        running = true;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public boolean isRunning() {
        return running;
    }
}
