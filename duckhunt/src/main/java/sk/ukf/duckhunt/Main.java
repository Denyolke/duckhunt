package sk.ukf.duckhunt;

import javafx.application.Application;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.ImageCursor;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    Group root = new Group();
    int screenWidth = 1280;
    int screenHeight = 720;
    String pozadie = "pozadie.png";

    @Override
    public void start(Stage stage) throws IOException {
        Scene scene = new Scene(root, screenWidth, screenHeight);
        stage.setTitle("Dániel Tátyi - DuckHunt");
        stage.setScene(scene);
        stage.show();
        stage.setResizable(false);
        Image cursorImage = new Image("CrossHair.png");
        double hotspotX = cursorImage.getWidth() / 2;
        double hotspotY = cursorImage.getHeight() / 2;
        ImageCursor customCursor = new ImageCursor(cursorImage, hotspotX, hotspotY);


        scene.setCursor(customCursor);

        Game game = new Game(screenWidth,screenHeight,pozadie);
        root.getChildren().add(game);

    }

    public static void main(String[] args) {
        launch();
    }
}