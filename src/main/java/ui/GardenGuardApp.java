package ui;

import audio.SoundManager;
import engine.GameEngine;
import engine.GameStatus;
import engine.LawnGrid;
import model.plant.PlantType;
import javafx.animation.AnimationTimer;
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
import javafx.stage.Stage;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Main JavaFX application window for Garden Guard (Plants vs. Zombies OOP Edition).
 */
public class GardenGuardApp extends Application {

    private GameEngine engine;
    private SoundManager soundManager;
    private GardenGuardCanvasRenderer renderer;

    private PlantType selectedPlant = PlantType.SUNFLOWER;
    private boolean shovelMode = false;
    private double speedMultiplier = 1.0;
    private int hoverRow = -1;
    private int hoverCol = -1;

    private Label sunLabel;
    private Label waveLabel;
    private Label scoreLabel;
    private Button nextWaveBtn;
    private Button speedBtn;
    private Button pauseBtn;
    private Button muteBtn;
    private Button shovelBtn;
    private final Map<PlantType, Button> seedButtons = new EnumMap<>(PlantType.class);

    /**
     * Initializes the primary stage, stylesheet, HUD bars, lawn canvas, and 60 FPS game loop.
     *
     * @param stage primary JavaFX window
     */
    @Override
    public void start(Stage stage) {
        soundManager = new SoundManager();
        renderer = new GardenGuardCanvasRenderer();
        initEngine();

        Canvas canvas = buildLawnCanvas();
        VBox topArea = new VBox(buildTopBar(), buildSeedBar());

        BorderPane root = new BorderPane();
        root.setTop(topArea);
        root.setCenter(canvas);

        Scene scene = new Scene(root);
        URL cssUrl = getClass().getResource("/styles/garden-guard.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Garden Guard");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        startGameLoop(canvas.getGraphicsContext2D());
    }

    private void initEngine() {
        engine = new GameEngine();
        engine.setEventListener(soundManager::play);
        selectedPlant = PlantType.SUNFLOWER;
        shovelMode = false;
        speedMultiplier = 1.0;
    }

    private HBox buildTopBar() {
        sunLabel = new Label("Sun: 150");
        sunLabel.getStyleClass().add("sun-badge");
        sunLabel.setMinWidth(Region.USE_PREF_SIZE);

        waveLabel = new Label("Wave: 0/5");
        waveLabel.getStyleClass().add("stat-badge");
        waveLabel.setMinWidth(Region.USE_PREF_SIZE);

        scoreLabel = new Label("Score: 0");
        scoreLabel.getStyleClass().add("stat-badge");
        scoreLabel.setMinWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        nextWaveBtn = new Button("Next Wave");
        nextWaveBtn.getStyleClass().add("ctrl-btn");
        nextWaveBtn.setMinWidth(Region.USE_PREF_SIZE);
        nextWaveBtn.setOnAction(e -> engine.startNextWave());

        speedBtn = new Button("1x");
        speedBtn.getStyleClass().add("ctrl-btn");
        speedBtn.setMinWidth(Region.USE_PREF_SIZE);
        speedBtn.setOnAction(e -> {
            speedMultiplier = (speedMultiplier == 1.0) ? 2.0 : 1.0;
            speedBtn.setText(speedMultiplier == 2.0 ? "2x" : "1x");
        });

        muteBtn = new Button("Sound: ON");
        muteBtn.getStyleClass().add("ctrl-btn");
        muteBtn.setMinWidth(Region.USE_PREF_SIZE);
        muteBtn.setOnAction(e -> {
            soundManager.toggleMute();
            muteBtn.setText(soundManager.isMuted() ? "Sound: OFF" : "Sound: ON");
        });

        pauseBtn = new Button("Pause");
        pauseBtn.getStyleClass().add("ctrl-btn");
        pauseBtn.setMinWidth(Region.USE_PREF_SIZE);
        pauseBtn.setOnAction(e -> {
            engine.togglePause();
            pauseBtn.setText(engine.getStatus() == GameStatus.PAUSED ? "Resume" : "Pause");
        });

        Button restartBtn = new Button("Restart");
        restartBtn.getStyleClass().add("shovel-btn");
        restartBtn.setStyle("-fx-padding: 5 8 5 8;");
        restartBtn.setMinWidth(Region.USE_PREF_SIZE);
        restartBtn.setOnAction(e -> {
            initEngine();
            speedBtn.setText("1x");
            pauseBtn.setText("Pause");
            refreshSeedHighlights();
        });

        HBox bar = new HBox(6, sunLabel, waveLabel, scoreLabel, spacer,
                nextWaveBtn, speedBtn, muteBtn, pauseBtn, restartBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    private HBox buildSeedBar() {
        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("seed-bar");

        for (PlantType type : PlantType.values()) {
            Button btn = new Button(type.getDisplayName() + "\n" + type.getSunCost() + " Sun");
            btn.getStyleClass().add("seed-btn");
            btn.setPrefWidth(116);
            btn.setOnAction(e -> {
                selectedPlant = type;
                shovelMode = false;
                refreshSeedHighlights();
            });
            seedButtons.put(type, btn);
            bar.getChildren().add(btn);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        shovelBtn = new Button("Shovel\n(Remove)");
        shovelBtn.getStyleClass().add("shovel-btn");
        shovelBtn.setOnAction(e -> {
            shovelMode = !shovelMode;
            if (shovelMode) {
                selectedPlant = null;
            }
            refreshSeedHighlights();
        });

        bar.getChildren().addAll(spacer, shovelBtn);
        refreshSeedHighlights();
        return bar;
    }

    private Canvas buildLawnCanvas() {
        LawnGrid grid = engine.getGrid();
        Canvas canvas = new Canvas(grid.getWidthPixels(), grid.getHeightPixels());

        canvas.setOnMouseMoved(e -> {
            hoverCol = engine.getGrid().pixelToCol(e.getX());
            hoverRow = engine.getGrid().pixelToRow(e.getY());
        });

        canvas.setOnMouseExited(e -> {
            hoverCol = -1;
            hoverRow = -1;
        });

        canvas.setOnMouseClicked(e -> {
            if (engine.collectSunAt(e.getX(), e.getY())) {
                return;
            }
            int col = engine.getGrid().pixelToCol(e.getX());
            int row = engine.getGrid().pixelToRow(e.getY());
            if (shovelMode) {
                engine.removePlant(row, col);
            } else if (selectedPlant != null) {
                engine.plantSeed(selectedPlant, row, col);
            }
        });

        return canvas;
    }

    private void refreshSeedHighlights() {
        for (Map.Entry<PlantType, Button> entry : seedButtons.entrySet()) {
            Button btn = entry.getValue();
            btn.getStyleClass().remove("seed-btn-selected");
            if (!shovelMode && entry.getKey() == selectedPlant) {
                btn.getStyleClass().add("seed-btn-selected");
            }
        }
        shovelBtn.getStyleClass().remove("shovel-btn-selected");
        if (shovelMode) {
            shovelBtn.getStyleClass().add("shovel-btn-selected");
        }
    }

    private void startGameLoop(GraphicsContext gc) {
        AnimationTimer timer = new AnimationTimer() {
            private long lastNanos = -1;
            private double hudAccum = 0.0;

            @Override
            public void handle(long now) {
                if (lastNanos < 0) {
                    lastNanos = now;
                    refreshHud();
                    return;
                }
                double rawDt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;

                engine.update(rawDt * speedMultiplier);
                renderer.render(gc, engine, selectedPlant, shovelMode, hoverRow, hoverCol);

                hudAccum += rawDt;
                if (hudAccum >= 0.1) {
                    hudAccum = 0.0;
                    refreshHud();
                }
            }
        };
        timer.start();
    }

    private void refreshHud() {
        sunLabel.setText("Sun: " + engine.getSun());
        waveLabel.setText("Wave: " + engine.getWaveManager().getCurrentWave()
                + " / " + engine.getWaveManager().getTotalWaves());
        scoreLabel.setText("Score: " + engine.getScore());
        nextWaveBtn.setDisable(!engine.canStartNextWave());

        for (Map.Entry<PlantType, Button> entry : seedButtons.entrySet()) {
            PlantType type = entry.getKey();
            Button btn = entry.getValue();
            double cd = engine.getSeedCooldown(type);
            if (cd > 0.0) {
                btn.setText(String.format("%s\nWait %.1fs", type.getDisplayName(), cd));
                btn.setDisable(true);
            } else {
                btn.setText(type.getDisplayName() + "\n" + type.getSunCost() + " Sun");
                btn.setDisable(engine.getSun() < type.getSunCost());
            }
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