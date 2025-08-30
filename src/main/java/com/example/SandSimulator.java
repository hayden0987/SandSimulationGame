package com.example;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class SandSimulator extends Application {

    static final int WIDTH = 200;
    static final int HEIGHT = 200;
    static final int SCALE = 3; // zoom factor for display

    private ParticleGrid grid;
    private WritableImage image;
    private PixelWriter pw;
    private Random rand = new Random();

    @Override
    public void start(Stage stage) {
        grid = new ParticleGrid(WIDTH, HEIGHT);
        image = new WritableImage(WIDTH, HEIGHT);
        pw = image.getPixelWriter();

        Canvas canvas = new Canvas(WIDTH * SCALE, HEIGHT * SCALE);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Mouse controls
        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            int x = (int) (e.getX() / SCALE);
            int y = (int) (e.getY() / SCALE);
            addParticle(x, y, ParticleType.SAND);
        });
        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            int x = (int) (e.getX() / SCALE);
            int y = (int) (e.getY() / SCALE);
            addParticle(x, y, ParticleType.SAND);
        });

        // Game loop
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                grid.update();
                updateFrame();
                gc.drawImage(image, 0, 0, WIDTH * SCALE, HEIGHT * SCALE);
            }
        };
        timer.start();

        stage.setScene(new Scene(new StackPane(canvas)));
        stage.setTitle("Falling Sand Simulation");
        stage.show();
    }

    /** Add a particle and immediately draw it **/
    private void addParticle(int x, int y, ParticleType type) {
        if (grid.inBounds(x, y) && grid.get(x, y) == null) {
            Particle p = new Particle(type);
            grid.set(x, y, p);
            pw.setColor(x, y, p.getColor()); // draw immediately
        }
    }

    /** Redraw changed pixels each frame **/
    private void updateFrame() {
        for (Point2D p : grid.getChangedPixels()) {
            Particle particle = grid.get((int) p.getX(), (int) p.getY());
            if (particle == null) {
                pw.setColor((int) p.getX(), (int) p.getY(), Color.BLACK);
            } else {
                pw.setColor((int) p.getX(), (int) p.getY(), particle.getColor());
            }
        }
        grid.clearChangedPixels();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// ================== PARTICLE GRID ==================

class ParticleGrid {
    private Particle[][] grid;
    private Set<Point2D> changedPixels = new HashSet<>();
    private Random rand = new Random();

    public ParticleGrid(int width, int height) {
        grid = new Particle[height][width];
    }

    public boolean inBounds(int x, int y) {
        return y >= 0 && y < grid.length && x >= 0 && x < grid[0].length;
    }

    public Particle get(int x, int y) {
        if (!inBounds(x, y)) return null;
        return grid[y][x];
    }

    public void set(int x, int y, Particle p) {
        if (inBounds(x, y)) {
            grid[y][x] = p;
            changedPixels.add(new Point2D(x, y));
        }
    }

    public Set<Point2D> getChangedPixels() {
        return changedPixels;
    }

    public void clearChangedPixels() {
        changedPixels.clear();
    }

    /** Update falling physics **/
    public void update() {
        for (int y = grid.length - 2; y >= 0; y--) { // skip bottom row
            for (int x = 0; x < grid[0].length; x++) {
                Particle p = grid[y][x];
                if (p == null) continue;

                if (p.type == ParticleType.SAND) {
                    // Try straight down
                    if (grid[y + 1][x] == null) {
                        move(x, y, x, y + 1);
                    }
                    // Try diagonal down left or right
                    else {
                        int dir = rand.nextBoolean() ? -1 : 1;
                        if (inBounds(x + dir, y + 1) && grid[y + 1][x + dir] == null) {
                            move(x, y, x + dir, y + 1);
                        }
                    }
                }
            }
        }
    }

    private void move(int x1, int y1, int x2, int y2) {
        grid[y2][x2] = grid[y1][x1];
        grid[y1][x1] = null;
        changedPixels.add(new Point2D(x1, y1));
        changedPixels.add(new Point2D(x2, y2));
    }
}

// ================== PARTICLE ==================

class Particle {
    ParticleType type;

    public Particle(ParticleType type) {
        this.type = type;
    }

    public Color getColor() {
        switch (type) {
            case SAND: return Color.YELLOW;
            case WATER: return Color.BLUE;
            default: return Color.GRAY;
        }
    }
}

enum ParticleType {
    SAND,
    WATER
}
