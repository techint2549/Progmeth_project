package ui;

import engine.GameEngine;
import engine.GameStatus;
import engine.LawnGrid;
import model.SunToken;
import model.plant.Plant;
import model.plant.PlantType;
import model.projectile.Pea;
import model.zombie.ConeheadZombie;
import model.zombie.Zombie;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Renders the 5x9 backyard lawn, stylized plants, zombies, peas, suns, and overlays
 * onto a JavaFX {@link GraphicsContext}.
 */
public class GardenGuardCanvasRenderer {

    /**
     * Draws one complete frame of the game world onto the canvas.
     *
     * @param gc            graphics context of the lawn canvas
     * @param engine        active game engine containing entity states
     * @param selectedPlant currently selected seed packet, or {@code null}
     * @param shovelMode    {@code true} when the player is holding the shovel
     * @param hoverRow      hovered lawn row index, or {@code -1}
     * @param hoverCol      hovered lawn column index, or {@code -1}
     */
    public void render(GraphicsContext gc, GameEngine engine, PlantType selectedPlant,
                       boolean shovelMode, int hoverRow, int hoverCol) {
        LawnGrid grid = engine.getGrid();
        int tile = LawnGrid.TILE_SIZE;

        drawLawn(gc, tile);
        drawHoverPreview(gc, engine, selectedPlant, shovelMode, hoverRow, hoverCol, tile);
        drawPlants(gc, engine);
        drawZombies(gc, engine);
        drawPeas(gc, engine);
        drawSunTokens(gc, engine);
        drawOverlayIfNeeded(gc, engine, grid.getWidthPixels(), grid.getHeightPixels());
    }

    private void drawLawn(GraphicsContext gc, int tile) {
        for (int r = 0; r < LawnGrid.ROWS; r++) {
            for (int c = 0; c < LawnGrid.COLS; c++) {
                boolean even = (r + c) % 2 == 0;
                gc.setFill(even ? Color.web("#3f8f3f") : Color.web("#4da84d"));
                gc.fillRect(c * tile, r * tile, tile, tile);
                gc.setStroke(Color.web("#2f6f2f", 0.45));
                gc.strokeRect(c * tile, r * tile, tile, tile);
            }
        }
        // Subtle house defense boundary on far left
        gc.setFill(Color.web("#dc2626", 0.35));
        gc.fillRect(0, 0, 10, LawnGrid.ROWS * tile);
    }

    private void drawHoverPreview(GraphicsContext gc, GameEngine engine, PlantType selectedPlant,
                                  boolean shovelMode, int row, int col, int tile) {
        if (!engine.getGrid().isInBounds(row, col)) {
            return;
        }
        double x = col * tile;
        double y = row * tile;

        if (shovelMode) {
            boolean hasPlant = engine.getPlantAt(row, col).isPresent();
            gc.setFill(hasPlant ? Color.web("#ef4444", 0.42) : Color.web("#ffffff", 0.15));
            gc.fillRect(x, y, tile, tile);
        } else if (selectedPlant != null) {
            boolean canPlace = engine.getPlantAt(row, col).isEmpty()
                    && engine.getSun() >= selectedPlant.getSunCost()
                    && engine.getSeedCooldown(selectedPlant) <= 0.0;
            gc.setFill(canPlace ? Color.web("#bef264", 0.35) : Color.web("#ef4444", 0.35));
            gc.fillRect(x, y, tile, tile);
        }
    }

    private void drawPlants(GraphicsContext gc, GameEngine engine) {
        for (Plant plant : engine.getPlants()) {
            double cx = plant.getCenterX();
            double cy = plant.getCenterY();

            // Leaf base
            gc.setFill(Color.web("#166534"));
            gc.fillOval(cx - 22, cy + 12, 44, 14);

            switch (plant.getType()) {
                case SUNFLOWER -> {
                    gc.setFill(Color.web("#facc15"));
                    gc.fillOval(cx - 22, cy - 22, 44, 44);
                    gc.setFill(Color.web("#78350f"));
                    gc.fillOval(cx - 13, cy - 13, 26, 26);
                    gc.setFill(Color.WHITE);
                    gc.fillOval(cx - 6, cy - 5, 4, 4);
                    gc.fillOval(cx + 2, cy - 5, 4, 4);
                }
                case PEASHOOTER -> {
                    gc.setFill(Color.web("#22c55e"));
                    gc.fillOval(cx - 18, cy - 18, 36, 36);
                    gc.fillRoundRect(cx + 8, cy - 9, 18, 14, 6, 6);
                    gc.setFill(Color.web("#14532d"));
                    gc.fillOval(cx + 21, cy - 6, 6, 8);
                    gc.setFill(Color.BLACK);
                    gc.fillOval(cx + 2, cy - 9, 5, 5);
                }
                case SNOW_PEA -> {
                    gc.setFill(Color.web("#38bdf8"));
                    gc.fillOval(cx - 18, cy - 18, 36, 36);
                    gc.fillRoundRect(cx + 8, cy - 9, 18, 14, 6, 6);
                    gc.setFill(Color.web("#e0f2fe"));
                    gc.fillOval(cx - 12, cy - 12, 8, 8);
                    gc.setFill(Color.BLACK);
                    gc.fillOval(cx + 2, cy - 9, 5, 5);
                }
                case WALL_NUT -> {
                    gc.setFill(Color.web("#b45309"));
                    gc.fillOval(cx - 19, cy - 23, 38, 46);
                    gc.setStroke(Color.web("#78350f"));
                    gc.setLineWidth(2.0);
                    gc.strokeOval(cx - 19, cy - 23, 38, 46);
                    gc.setLineWidth(1.0);
                    gc.setFill(Color.WHITE);
                    gc.fillOval(cx - 9, cy - 9, 6, 6);
                    gc.fillOval(cx + 3, cy - 9, 6, 6);
                    gc.setFill(Color.BLACK);
                    gc.fillOval(cx - 7, cy - 7, 3, 3);
                    gc.fillOval(cx + 5, cy - 7, 3, 3);
                }
                case CHERRY_BOMB -> {
                    gc.setStroke(Color.web("#15803d"));
                    gc.setLineWidth(3.0);
                    gc.strokeLine(cx - 10, cy, cx, cy - 22);
                    gc.strokeLine(cx + 10, cy, cx, cy - 22);
                    gc.setLineWidth(1.0);
                    gc.setFill(Color.web("#dc2626"));
                    gc.fillOval(cx - 22, cy - 6, 22, 22);
                    gc.fillOval(cx, cy - 6, 22, 22);
                    gc.setFill(Color.web("#fde047"));
                    gc.fillOval(cx - 4, cy - 26, 8, 8);
                }
            }

            if (plant.getHp() < plant.getMaxHp()) {
                drawHealthBar(gc, cx, cy - 28, 38, plant.getHp() / plant.getMaxHp());
            }
        }
    }

    private void drawZombies(GraphicsContext gc, GameEngine engine) {
        for (Zombie z : engine.getZombies()) {
            double x = z.getX();
            double y = z.getY();

            // Frost slow aura
            if (z.isSlowed()) {
                gc.setStroke(Color.web("#38bdf8"));
                gc.setLineWidth(3.0);
                gc.strokeOval(x - 20, y - 26, 40, 52);
                gc.setLineWidth(1.0);
            }

            // Coat / torso
            gc.setFill(Color.web("#4b5563"));
            gc.fillRoundRect(x - 13, y - 4, 26, 28, 6, 6);

            // Outstretched zombie arm
            gc.setFill(Color.web("#84cc16"));
            gc.fillRect(x - 24, y + 2, 14, 6);

            // Zombie head
            gc.setFill(z.isSlowed() ? Color.web("#67e8f9") : Color.web("#84cc16"));
            gc.fillOval(x - 14, y - 25, 28, 26);
            gc.setFill(Color.WHITE);
            gc.fillOval(x - 9, y - 18, 6, 6);
            gc.setFill(Color.RED);
            gc.fillOval(x - 8, y - 16, 3, 3);

            // Type-specific headgear
            if (z instanceof ConeheadZombie cone && cone.hasCone()) {
                gc.setFill(Color.web("#f97316"));
                gc.fillPolygon(
                        new double[]{x - 13, x + 13, x},
                        new double[]{y - 20, y - 20, y - 40},
                        3
                );
            } else if ("Runner".equals(z.getTypeName())) {
                gc.setFill(Color.web("#ef4444"));
                gc.fillRect(x - 14, y - 22, 28, 5);
            } else if ("Buckethead".equals(z.getTypeName())) {
                gc.setFill(Color.web("#94a3b8"));
                gc.fillRoundRect(x - 14, y - 36, 28, 18, 4, 4);
                gc.setStroke(Color.web("#334155"));
                gc.strokeRoundRect(x - 14, y - 36, 28, 18, 4, 4);
            }

            drawHealthBar(gc, x, y - 42, 34, z.getHp() / z.getMaxHp());
        }
    }

    private void drawPeas(GraphicsContext gc, GameEngine engine) {
        for (Pea pea : engine.getPeas()) {
            boolean frozen = "FrozenPea".equals(pea.getTypeName());
            gc.setFill(frozen ? Color.web("#38bdf8") : Color.web("#86efac"));
            gc.fillOval(pea.getX() - 7, pea.getY() - 7, 14, 14);
            gc.setStroke(frozen ? Color.web("#e0f2fe") : Color.web("#15803d"));
            gc.strokeOval(pea.getX() - 7, pea.getY() - 7, 14, 14);
        }
    }

    private void drawSunTokens(GraphicsContext gc, GameEngine engine) {
        for (SunToken token : engine.getSunTokens()) {
            double x = token.getX();
            double y = token.getY();
            double r = SunToken.RADIUS;

            gc.setFill(Color.web("#fde047", 0.45));
            gc.fillOval(x - r - 4, y - r - 4, (r + 4) * 2, (r + 4) * 2);
            gc.setFill(Color.web("#facc15"));
            gc.fillOval(x - r, y - r, r * 2, r * 2);
            gc.setStroke(Color.web("#ea580c"));
            gc.setLineWidth(2.0);
            gc.strokeOval(x - r, y - r, r * 2, r * 2);
            gc.setLineWidth(1.0);

            gc.setFill(Color.web("#78350f"));
            gc.setFont(Font.font("System", FontWeight.BOLD, 12));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("+" + token.getValue(), x, y + 4);
        }
    }

    private void drawHealthBar(GraphicsContext gc, double cx, double y, double width, double ratio) {
        double clamped = Math.max(0.0, Math.min(1.0, ratio));
        gc.setFill(Color.web("#111827"));
        gc.fillRect(cx - width / 2.0, y, width, 5);
        gc.setFill(clamped > 0.4 ? Color.web("#22c55e") : Color.web("#ef4444"));
        gc.fillRect(cx - width / 2.0, y, width * clamped, 5);
    }

    private void drawOverlayIfNeeded(GraphicsContext gc, GameEngine engine, double w, double h) {
        GameStatus status = engine.getStatus();
        if (status == GameStatus.PLAYING) {
            return;
        }
        gc.setFill(Color.web("#000000", 0.68));
        gc.fillRect(0, 0, w, h);

        String message;
        Color color;
        switch (status) {
            case PAUSED -> {
                message = "PAUSED";
                color = Color.web("#38bdf8");
            }
            case VICTORY -> {
                message = "VICTORY! Garden Saved!  Score: " + engine.getScore();
                color = Color.web("#4ade80");
            }
            default -> {
                message = "THE ZOMBIES ATE YOUR BRAINS!  Score: " + engine.getScore();
                color = Color.web("#f87171");
            }
        }
        gc.setFill(color);
        gc.setFont(Font.font("System", FontWeight.BOLD, 28));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(message, w / 2.0, h / 2.0);
    }
}