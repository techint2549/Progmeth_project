package ui;

import audio.SoundManager;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Main JavaFX application window for Garden Guard (Plants vs. Zombies).
 * Manages the top HUD bar, plant seed selector, shovel toggle, and 5x9 lawn canvas.
 */
public class PvZApp extends Application {

    private static final int ROWS = 5;
    private static final int COLS = 9;
    private static final int TILE_SIZE = 84;

    private SoundManager soundManager;
    private int hoverRow = -1;
    private int hoverCol = -1;
    private String selectedSeed = "Sunflower";
    private boolean shovelMode = false;

    /**
     * Initializes the primary stage, stylesheet, HUD bars, and lawn canvas.
     *
     * @param stage primary JavaFX window
     */
    @Override
    public void start(Stage stage) {
        soundManager = new SoundManager();

        Canvas canvas = buildLawnCanvas();
        VBox topArea = new VBox(buildTopBar(), buildSeedBar());

        BorderPane root = new BorderPane();
        root.setTop(topArea);
        root.setCenter(canvas);

        Scene scene = new Scene(root);
        URL cssUrl = getClass().getResource("/styles/pvz.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Garden Guard");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        drawLawn(canvas.getGraphicsContext2D());
    }

    /**
     * Builds the top status bar displaying sun count, wave progress, score, and mute toggle.
     *
     * @return configured top {@link HBox}
     */
    private HBox buildTopBar() {
        Label sunLabel = new Label("Sun: 150");
        sunLabel.getStyleClass().add("sun-badge");
        sunLabel.setMinWidth(Region.USE_PREF_SIZE);

        Label waveLabel = new Label("Wave: 0/5");
        waveLabel.getStyleClass().add("stat-badge");
        waveLabel.setMinWidth(Region.USE_PREF_SIZE);

        Label scoreLabel = new Label("Score: 0");
        scoreLabel.getStyleClass().add("stat-badge");
        scoreLabel.setMinWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button muteBtn = new Button("Sound: ON");
        muteBtn.getStyleClass().add("ctrl-btn");
        muteBtn.setMinWidth(Region.USE_PREF_SIZE);
        muteBtn.setOnAction(e -> {
            soundManager.toggleMute();
            muteBtn.setText(soundManager.isMuted() ? "Sound: OFF" : "Sound: ON");
        });

        HBox bar = new HBox(6, sunLabel, waveLabel, scoreLabel, spacer, muteBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("top-bar");
        return bar;
    }
    private HBox buildSeedBar() {
        String[] plants = {
                "Sunflower (50)", "Peashooter (100)", "Snow Pea (175)", "Wall-nut (50)", "Cherry Bomb (150)"
        };
        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("seed-bar");

        for (String name : plants) {
            Button btn = new Button(name);
            btn.getStyleClass().add("seed-btn");
            btn.setOnAction(e -> {
                selectedSeed = name;
                shovelMode = false;
                soundManager.play("sun");
            });
            bar.getChildren().add(btn);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button shovelBtn = new Button("Shovel");
        shovelBtn.getStyleClass().add("shovel-btn");
        shovelBtn.setOnAction(e -> {
            shovelMode = !shovelMode;
            soundManager.play("plant");
        });

        bar.getChildren().addAll(spacer, shovelBtn);
        return bar;
    }

    /**
     * Creates the interactive 5x9 lawn canvas with hover and click handlers.
     *
     * @return configured {@link Canvas}
     */
    private Canvas buildLawnCanvas() {
        Canvas canvas = new Canvas(COLS * TILE_SIZE, ROWS * TILE_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        canvas.setOnMouseMoved(e -> {
            hoverCol = (int) (e.getX() / TILE_SIZE);
            hoverRow = (int) (e.getY() / TILE_SIZE);
            drawLawn(gc);
        });

        canvas.setOnMouseClicked(e -> soundManager.play("plant"));
        return canvas;
    }

    /**
     * Renders the checkerboard lawn tiles and current mouse hover highlight.
     *
     * @param gc graphics context of the lawn canvas
     */
    private void drawLawn(GraphicsContext gc) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                gc.setFill((r + c) % 2 == 0 ? Color.web("#3f8f3f") : Color.web("#4da84d"));
                gc.fillRect(c * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
        if (hoverRow >= 0 && hoverRow < ROWS && hoverCol >= 0 && hoverCol < COLS) {
            gc.setFill(shovelMode ? Color.web("#ef4444", 0.35) : Color.web("#bef264", 0.35));
            gc.fillRect(hoverCol * TILE_SIZE, hoverRow * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
    }

    /**
     * Launches the JavaFX runtime.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
