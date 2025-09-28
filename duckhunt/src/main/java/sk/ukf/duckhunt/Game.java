package sk.ukf.duckhunt;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.*;

public class Game extends Group {
    private ImageView bg;
    private ImageView ps;
    private ImageView mb;
    private String actualMusic;
    private Map<String, Media> mediaMap = new HashMap<>();
    private List<MediaPlayer> mediaPlayers = new ArrayList<>();
    private ImageView bulletImageView = new ImageView();
    private List<Duck> ducks;
    private MyTimer timer;
    private boolean isPaused;
    private boolean isMuted;
    private final int maxBullets = 5;
    private Random rand = new Random();
    private int DuckCount;
    private int duckSpawn=15;
    private int bullet = 5;
    private Text gameOverText;
    private Text gameStartText;
    private Text playText;
    private Text exitText;
    private Text pausePauseText;
    private Text pauseExitText;
    private Text pauseResumeText;
    private Text scoreText;
    private Text scoreTextFull;
    boolean gameStarted = false;
    private Timeline counterTimeline;
    private int elapsedTime = 0;
    private Text timerText;
    private final int basePoints = 100;
    private final int timePenaltyInSec = 20;
    private int halfX;
    private int halfY;
    private int width;
    private int height;
    private int finalScore;
    Font costumFont;

    public Game(int width, int height, String imgpath) {
        this.DuckCount = duckSpawn;
        this.width = width;
        this.height = height;
        this.halfX = width/2;
        this.halfY = height/2;

         costumFont = Font.loadFont(
                getClass().getResourceAsStream("/fonts/megamax.ttf"), 50);

        // Background image
        Image background = new Image(imgpath, width, height, false, false);
        bg = new ImageView(background);
        getChildren().add(bg);

        // Music setup
        actualMusic = "/sounds/TheJoyfulAdventure.mp3";

        loadMedia("/sounds/Jaguar.mp3");
        loadMedia("/sounds/Gunshot.mp3");
        loadMedia("/sounds/Shoot.mp3");
        loadMedia("/sounds/Reload.mp3");
        loadMedia("/sounds/TheJoyfulAdventure.mp3");
        playSound(actualMusic, 1, true);

        // Timer setup
        timer = new MyTimer(this);
        isPaused = false;

        // Ducks setup
        ducks = new ArrayList<>();
        for (int i = 0; i < DuckCount; i++) {
            Duck duck = new Duck(rand.nextInt(50, 120));
            double startX = rand.nextInt(-650, -50);
            double startY = rand.nextInt(10, 400);
            duck.setPosition(startX, startY);

            if(isPaused)
            {
                return;

            }
            else{
                duck.setOnMouseClicked(() -> killDuck(duck));
            }


            ducks.add(duck);
            getChildren().add(duck.getDuckView());
            duck.startAnimation();
        }

        pauseButton();
        ps.setOnMouseClicked(evt -> togglePause());

        muteButton();
        mb.setOnMouseClicked(evt -> toggleMute());



        setFocusTraversable(true);
        requestFocus();
        setOnKeyPressed(this::reload);
        startScreen();
    }

    public void startTimer() {
        timer.start();
    }

    public void stopTimer() {
        timer.stop();
    }

    private void playSound(String soundPath, double volume, boolean loop) {
        Media media = mediaMap.get(soundPath);
        if (media == null) {
            System.err.println("Sound not loaded: " + soundPath);
            return;
        }
        MediaPlayer mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setVolume(volume);
        if (loop) {
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        }
        mediaPlayers.add(mediaPlayer);
        mediaPlayer.setOnEndOfMedia(() -> mediaPlayers.remove(mediaPlayer));
        mediaPlayer.play();
    }

    private void stopSound(String soundPath) {
        for (MediaPlayer mediaPlayer : mediaPlayers) {
            if (mediaPlayer.getMedia().getSource().endsWith(soundPath)) {
                mediaPlayer.stop();
                mediaPlayers.remove(mediaPlayer);
                break;
            }
        }
    }

    private void loadMedia(String soundPath) {
        URL resource = getClass().getResource(soundPath);
        if (resource == null) {
            System.err.println("File not found: " + soundPath);
            return;
        }
        mediaMap.put(soundPath, new Media(resource.toString()));
    }

    public void update(double deltaTime) {
        if (isPaused) return;
        gameEnd();
        showBullets();
        calculateScore();

        for (Duck duck : ducks) {
            if (!duck.isDead()) {
                double newX = duck.getX() + deltaTime * 0.0000001 * rand.nextDouble(1, 5);
                double newY = duck.getY();
                if (newX > 1280) {
                    newX = -duck.getDuckView().getFitWidth();
                }
                duck.setPosition(newX, newY);
            } else {
                // Make dead ducks fall
                double newY = duck.getY() + deltaTime * 0.00001 * 0.05; // Fall speed
                duck.setPosition(duck.getX(), newY);

                // Remove duck if it falls below screen
                if (newY > 720) {
                    ducks.remove(duck);
                    getChildren().remove(duck.getDuckView());
                    break;
                }
            }
        }
    }

    private void killDuck(Duck duck) {
        if (duck.isDead()) return;
        System.out.println(gameStarted);
        if (bullet > 0 && (gameStarted)) {
            shoot();
            duck.setDead();
            DuckCount--;


        }

    }

    public void reload(KeyEvent event) {
        System.out.println("Key pressed: " + event.getCode());
        if (event.getCode() == KeyCode.R) {
            if (bullet < maxBullets) {
                bullet++; // Refill bullets
                playSound("/sounds/Reload.mp3", 0.1, false); // Play reload sound
                System.out.println("Reloaded! Bullets: " + bullet);
                showBullets();
            }
        }
    }

    private void shoot() {
        if (bullet > 0) {
            bullet--;
            playSound("/sounds/Shoot.mp3", 0.1, false); // Gunshot sound
            System.out.println("Bullets:" + bullet);
            showBullets();
        }
    }

    private void showBullets() {
        getChildren().remove(bulletImageView);

        String imagePath = bullet + "Bullet.png"; // e.g., "5Bullet.png"
        Image bulletImage = new Image(imagePath);

        // Update the ImageView with the new image
        bulletImageView.setImage(bulletImage);
        bulletImageView.setX(1100);  // Position X
        bulletImageView.setY(10);    // Position Y
        bulletImageView.setFitWidth(138);
        bulletImageView.setFitHeight(30);

        // Add the updated ImageView to the scene
        getChildren().add(bulletImageView);
    }

    private void pauseButton() {
        Image pause = new Image("Pause.png");
        ps = new ImageView(pause);
        ps.setX(1200);
        ps.setY(680);
        ps.setFitWidth(30);
        ps.setFitHeight(30);



        getChildren().add(ps);
    }

    public void togglePause() {
        isPaused = !isPaused;

        if (isPaused) {
            stopTimer();
            counterTimeline.stop();
            stopSound(actualMusic);
            ducks.forEach(Duck::stopAnimation);
            gameStarted = false;

            // "Paused" text
            pausePauseText = new Text();
            pausePauseText.setText("P a u s e d");
            pausePauseText.setFont(costumFont);
            pausePauseText.setFill(Color.WHITE);
            pausePauseText.setStroke(Color.BLACK);

            // "Resume" text
            pauseResumeText = new Text();
            pauseResumeText.setText("Resume");
            pauseResumeText.setFont(costumFont);
            pauseResumeText.setFill(Color.WHITE);
            pauseResumeText.setStroke(Color.BLACK);
            pauseResumeText.setOnMouseClicked(evt -> togglePause());

            // "Exit" text
            pauseExitText = new Text();
            pauseExitText.setText("Exit");
            pauseExitText.setFont(costumFont);
            pauseExitText.setFill(Color.WHITE);
            pauseExitText.setStroke(Color.BLACK);
            pauseExitText.setOnMouseClicked(evt -> Platform.exit());

            // Centering on screen (width 1280, height 720)
            pausePauseText.setX(halfX - pausePauseText.getLayoutBounds().getWidth() / 2);
            pausePauseText.setY(halfY - 100); // Position above "Resume"

            pauseResumeText.setX(halfX - pauseResumeText.getLayoutBounds().getWidth() / 2);
            pauseResumeText.setY(halfY); // Centered vertically

            pauseExitText.setX(halfX - pauseExitText.getLayoutBounds().getWidth() / 2);
            pauseExitText.setY(halfY + 70); // Position below "Resume"

            getChildren().addAll(pausePauseText, pauseResumeText, pauseExitText);
        } else {
            startTimer();
            gameStarted = true;
            counterTimeline.play();
            playSound(actualMusic, 1, true);
            ducks.forEach(Duck::startAnimation);
            getChildren().removeAll(pausePauseText, pauseResumeText, pauseExitText);
        }
    }


    private void muteButton() {
        Image pause = new Image("Music.png");
        mb = new ImageView(pause);
        mb.setX(1150);
        mb.setY(680);
        mb.setFitWidth(30);
        mb.setFitHeight(30);

        getChildren().add(mb);
    }

    private void toggleMute(){
        isMuted = !isMuted;
        if (isMuted) {
        stopSound(actualMusic);
        }
        else {
            playSound(actualMusic, 1, true);
        }
    }

    public void gameEnd() {
        if (DuckCount == 0) {
            stopTimer();

            counterTimeline.stop();
            gameOverText = new Text();
            gameOverText.setText("Game Over");


            gameOverText.setFont(costumFont);
            gameOverText.setFill(Color.WHITE);
            gameOverText.setStroke(Color.BLACK);

            // Center the text on the screen
            gameOverText.setX((1280 - gameOverText.getLayoutBounds().getWidth()) / 2);
            gameOverText.setY(((720 - gameOverText.getLayoutBounds().getHeight()) / 2)-200);

            scoreText = new Text();
            scoreText.setText("Score: "+finalScore);
            scoreText.setFont(costumFont);
            scoreText.setFill(Color.WHITE);
            scoreText.setStroke(Color.BLACK);

            scoreText.setX((1280 - scoreText.getLayoutBounds().getWidth()) / 2);
            scoreText.setY(((720 - scoreText.getLayoutBounds().getHeight()) / 2));

            System.out.println("END");
            stopSound(actualMusic);
            playSound("/sounds/Jaguar.mp3", 1, false);

            TextInputDialog td = new TextInputDialog("");
            td.setHeaderText("Zadaj meno");
            td.show();

            td.setOnHidden(e -> {
                String name = td.getEditor().getText();

                // Kontrola, či používateľ zadal meno alebo zavrel okno
                if (name != null && !name.trim().isEmpty()) {
                    uloz_score(name); // Uloží skóre, len ak je meno zadané
                }

                // Ukončí program
                System.exit(0);
            });

            getChildren().addAll(gameOverText, scoreText);
        }
    }

    private void startGameTimer() {
        System.out.println("START");
        timerText = new Text();
        timerText.setText("0");
        timerText.setFill(Color.WHITE);
        timerText.setStroke(Color.BLACK);
        timerText.setX((1280 - timerText.getLayoutBounds().getWidth()) / 2);
        timerText.setY(((720 - timerText.getLayoutBounds().getHeight()) / 2)-300);
        timerText.setFont(costumFont);
        Font currentFont = timerText.getFont();
        Font customFontWithSize = Font.font(currentFont.getFamily(), 20);

       timerText.setFont(customFontWithSize);
        counterTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    elapsedTime++; // Increment the timer variable
                    timerText.setText("Time: " + elapsedTime + "s");

                })
        );
        getChildren().addAll(timerText);
        counterTimeline.setCycleCount(Timeline.INDEFINITE); // Run indefinitely
        counterTimeline.play(); // Start the timer
    }

    public void startScreen() {
        if (gameStarted) {
            return;
        }
        System.out.println("GAMESTART");

        gameStartText = new Text();
        playText = new Text();
        exitText = new Text();
        gameStartText.setText("D U C K H U N T");
        playText.setText("PLAY");
        playText.setOnMouseClicked(evt -> gameChanger());
        exitText.setText("EXIT");
        exitText.setOnMouseClicked(evt -> Platform.exit());

        gameStartText.setFill(Color.WHITE);
        gameStartText.setStroke(Color.BLACK);
        playText.setFill(Color.WHITE);
        playText.setStroke(Color.BLACK);
        exitText.setFill(Color.WHITE);
        exitText.setStroke(Color.BLACK);

        gameStartText.setX((width - gameStartText.getLayoutBounds().getWidth()) / 2 - 200);
        gameStartText.setY(((height - gameStartText.getLayoutBounds().getHeight()) / 2) - 200);
        playText.setX((width - playText.getLayoutBounds().getWidth()) / 2);
        playText.setY(((height - playText.getLayoutBounds().getHeight()) / 2) - 100);
        exitText.setX((width - exitText.getLayoutBounds().getWidth()) / 2);
        exitText.setY(((height - exitText.getLayoutBounds().getHeight()) / 2));

        gameStartText.setFont(costumFont);
        playText.setFont(costumFont);
        exitText.setFont(costumFont);
        getChildren().addAll(gameStartText, playText, exitText);
    }

    public void gameChanger() {
        gameStarted = true;
        getChildren().removeAll(gameStartText,playText,exitText);
        System.out.println("Game Started - Start screen removed");
        startTimer();
        startGameTimer();
        counterTimeline.play();
    }

    private void calculateScore(){
        getChildren().remove(scoreTextFull);
        int totalPoints = basePoints * duckSpawn; // Assuming 15 ducks
        int timePenalty = timePenaltyInSec * elapsedTime;
        finalScore = Math.max(0, totalPoints - timePenalty);

        scoreTextFull = new Text();
        scoreTextFull.setText("Score: " + finalScore);
        scoreTextFull.setFont(costumFont);
        scoreTextFull.setFill(Color.WHITE);
        scoreTextFull.setStroke(Color.BLACK);
        scoreTextFull.setX(50);
        scoreTextFull.setY(50);
        Font currentFont = scoreTextFull.getFont();
        Font customFontWithSize = Font.font(currentFont.getFamily(), 20);

        scoreTextFull.setFont(customFontWithSize);

        getChildren().addAll(scoreTextFull);

    }


    private void uloz_score(String name) {
        String URL = "jdbc:mysql://localhost/javafx";
        String login = "root";
        String password = "";

        try {
            Connection con = DriverManager.getConnection(URL, login, password);
            Statement stmt = con.createStatement();
            String sql = "INSERT INTO highscore (name, score) VALUES (\"" + name + "\"," + elapsedTime + ")";
            stmt.executeUpdate(sql);
            stmt.close();
            con.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}