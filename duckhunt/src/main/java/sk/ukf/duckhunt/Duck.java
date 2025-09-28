package sk.ukf.duckhunt;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

public class Duck {
    private Image[] frames; // Array to hold the two frames of the duck
    private Image deadFrame; // Image for the dead duck
    private ImageView duckView; // ImageView for rendering the duck
    private int currentFrameIndex; // Index of the current frame
    private Timeline animation; // Animation for frame switching
    private boolean isDead; // Status of the duck (alive or dead)
    private int Ducksize;

    public Duck(int size) {
        this.Ducksize = size;
        this.isDead = false; // Duck starts alive

        frames = new Image[2];
        frames[0] = new Image("duckR1.png", Ducksize, Ducksize, true, true);
        frames[1] = new Image("duckR2.png", Ducksize, Ducksize, true, true);
        deadFrame = new Image("duckDead.png", Ducksize, Ducksize, true, true);

        duckView = new ImageView(frames[0]);

        currentFrameIndex = 0;
        animation = new Timeline(new KeyFrame(Duration.millis(100), e -> updateFrame()));
        animation.setCycleCount(Timeline.INDEFINITE);
    }

    public void startAnimation() {
        if (!isDead) animation.play();
    }

    public void stopAnimation() {
        animation.stop();
    }

    private void updateFrame() {
        if (isDead) return;
        currentFrameIndex = (currentFrameIndex + 1) % frames.length;
        duckView.setImage(frames[currentFrameIndex]);
    }

    public void setDead() {
        isDead = true;
        duckView.setImage(deadFrame);
        stopAnimation();
    }

    public boolean isDead() {
        return isDead;
    }

    public ImageView getDuckView() {
        return duckView;
    }

    public void setPosition(double x, double y) {
        duckView.setX(x);
        duckView.setY(y);
    }

    public double getX() {
        return duckView.getX();
    }

    public double getY() {
        return duckView.getY();
    }

    public void setOnMouseClicked(Runnable onClick) {
        duckView.setOnMouseClicked(event -> onClick.run());
    }
}
