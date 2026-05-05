package org.example.demo;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import java.util.ArrayList;
//nastaveni zakladnich rozmeru
public class lode extends Application {
    int GRID_SIZE = 10;
    int TILE_SIZE = 55;
    int OFFSET_X = 50;
    int OFFSET_Y = 100;
//faze hry
    boolean setupPhase = true;
    boolean isPlayer1Turn = true;
    boolean gameOver = false;
    String statusMsg = "HRÁČ 1: ROZMÍSTI LODĚ";
    String winner = "";
//ulozeni dat
    ArrayList<Ship> p1Fleet = new ArrayList<>();
    ArrayList<Ship> p2Fleet = new ArrayList<>();
    int[][] p1Hits = new int[10][10];
    int[][] p2Hits = new int[10][10];
    ArrayList<Ship> shipyard = new ArrayList<>();

    Ship draggingShip = null;
//pripraveni programu a grafiky
    @Override
    public void start(Stage stage) {
        initShipyard();
        Canvas canvas = new Canvas(1000, 700);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        //reakce na kliknuti mysi
        canvas.setOnMousePressed(e -> {
            double mx = e.getX();
            double my = e.getY();

            if (gameOver) return;

            if (statusMsg.contains("KLIKNI PRO")) {
                if (setupPhase) {
                    isPlayer1Turn = false;
                    statusMsg = "HRÁČ 2: ROZMÍSTI LODĚ";
                    initShipyard();
                } else {
                    isPlayer1Turn = !isPlayer1Turn;
                    statusMsg = "PAL!";
                }
                return;
            }
//detekovani jestli jste klikli na loď
            if (setupPhase) {
                for (Ship s : shipyard) {
                    if (!s.placed && mx > s.x && mx < s.x + (s.horiz ? s.len * TILE_SIZE : TILE_SIZE)
                            && my > s.y && my < s.y + (s.horiz ? TILE_SIZE : s.len * TILE_SIZE)) {
                        draggingShip = s;
                        break;
                    }
                }
            } else {
                handleAttack(mx, my);
            }
        });
//táhnutí lodi a za co ji tahnu
        canvas.setOnMouseDragged(e -> {
            if (draggingShip != null) {
                draggingShip.x = (int) e.getX() - 25;
                draggingShip.y = (int) e.getY() - 25;
            }
        });
//pusteni lode na hraci pole
        canvas.setOnMouseReleased(e -> {
            if (draggingShip == null) return;
            int gx = (int) ((e.getX() - OFFSET_X) / TILE_SIZE);
            int gy = (int) ((e.getY() - OFFSET_Y) / TILE_SIZE);
//umisteni lode na hraci pole
            if (gx >= 0 && gx < 10 && gy >= 0 && gy < 10) {
                draggingShip.placed = true;
                draggingShip.x = OFFSET_X + gx * TILE_SIZE;
                draggingShip.y = OFFSET_Y + gy * TILE_SIZE;
                if (isPlayer1Turn) p1Fleet.add(draggingShip); else p2Fleet.add(draggingShip);
//prepnuti na druheho hrace po rozmisteni
                if ((isPlayer1Turn ? p1Fleet : p2Fleet).size() == 5) {
                    statusMsg = "HOTOVO! KLIKNI PRO DALŠÍHO...";
                    if (!isPlayer1Turn) setupPhase = false;
                }
            } else {
                draggingShip.x = 650;
            }
            draggingShip = null;
        });
//otoceni lode a slozeny vsech grafickych prvku do sebe
        Scene scene = new Scene(new StackPane(canvas));
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE && draggingShip != null) draggingShip.horiz = !draggingShip.horiz;
        });
//spousteni
        new AnimationTimer() {
            @Override public void handle(long now) { render(gc); }
        }.start();

        stage.setScene(scene);
        stage.setTitle("Bitva lodí - Ročníková práce");
        stage.show();
    }
//strelba
    void handleAttack(double mx, double my) {
        if (statusMsg.contains("KLIKNI")) return;
        int c = (int) ((mx - OFFSET_X) / TILE_SIZE);
        int r = (int) ((my - OFFSET_Y) / TILE_SIZE);
//kontrola střelby
        if (r < 0 || r >= 10 || c < 0 || c >= 10) return;
        int[][] hits = isPlayer1Turn ? p1Hits : p2Hits;
        if (hits[r][c] != 0) return;
//vyhodnocení streli zda se trefil nebo ne nebo strelil kam nemel
        ArrayList<Ship> targetFleet = isPlayer1Turn ? p2Fleet : p1Fleet;
        boolean hitSomething = false;

        for (Ship s : targetFleet) {
            int sx = (s.x - OFFSET_X) / TILE_SIZE;
            int sy = (s.y - OFFSET_Y) / TILE_SIZE;
            int w = s.horiz ? s.len : 1;
            int h = s.horiz ? 1 : s.len;

            if (c >= sx && c < sx + w && r >= sy && r < sy + h) {
                hitSomething = true;
                break;
            }
        }

        hits[r][c] = hitSomething ? 2 : 1;
        if (!hitSomething) statusMsg = "VEDLE! KLIKNI PRO STŘÍDÁNÍ...";
        else checkWin();
    }
//kontrola na konci tahu jestli hrac  nepotopil vsechny lode a nevyhral
    void checkWin() {
        ArrayList<Ship> enemy = isPlayer1Turn ? p2Fleet : p1Fleet;
        int[][] hits = isPlayer1Turn ? p1Hits : p2Hits;
        int totalPoints = 0;
        for (Ship s : enemy) totalPoints += s.len;

        int currentHits = 0;
        for (int i=0; i<10; i++) for (int j=0; j<10; j++) if (hits[i][j] == 2) currentHits++;


        if (currentHits == totalPoints) {
            gameOver = true;
            winner = isPlayer1Turn ? "1" : "2";
        }
    }
//vykreslovani more a herni mrizky
    void render(GraphicsContext gc) {
        gc.setFill(Color.DARKBLUE);
        gc.fillRect(0, 0, 1000, 700);

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                gc.setStroke(Color.WHITE);
                gc.strokeRect(OFFSET_X + j * TILE_SIZE, OFFSET_Y + i * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
// rozhodovani v jake jsme fazi
        if (setupPhase) {
            for (Ship s : (isPlayer1Turn ? p1Fleet : p2Fleet)) s.draw(gc);
            for (Ship s : shipyard) if (!s.placed) s.draw(gc);
        } else {
//rozhodovani toho co ma hrac videt
            ArrayList<Ship> enemyFleet = isPlayer1Turn ? p2Fleet : p1Fleet;
            int[][] currentHits = isPlayer1Turn ? p1Hits : p2Hits;
            for (Ship s : enemyFleet) {
                if (s.isSunk(currentHits)) s.draw(gc);
            }
            drawHits(gc);
        }

        if (draggingShip != null) draggingShip.draw(gc);
//vykresleni konce hry
        gc.setFill(Color.WHITE);
        gc.setFont(new Font(20));
        gc.fillText(statusMsg, 50, 50);
        if (gameOver) {
            gc.setFill(Color.YELLOW);
            gc.setFont(new Font(50));
            gc.fillText("VÍTĚZ HRÁČ " + winner, 350, 350);
        }
    }
//graficke znazorneni strel
    void drawHits(GraphicsContext gc) {
        int[][] h = isPlayer1Turn ? p1Hits : p2Hits;
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (h[r][c] == 1) {
                    gc.setFill(Color.WHITE);
                    gc.fillOval(OFFSET_X + c*TILE_SIZE + 20, OFFSET_Y + r*TILE_SIZE + 20, 15, 15);
                }
                if (h[r][c] == 2) {
                    gc.setFill(Color.RED);
                    gc.fillOval(OFFSET_X + c*TILE_SIZE + 10, OFFSET_Y + r*TILE_SIZE + 10, 35, 35);
                }
            }
        }
    }
//nacteti lodi vedle hraciho pole
    void initShipyard() {
        shipyard.clear();
        int[] sizes = {5, 4, 3, 3, 2};
        for (int i = 0; i < 5; i++) shipyard.add(new Ship(sizes[i], 650, 100 + i * 80));
    }
//vlastnosti objektu ship
    class Ship {
        int len, x, y;
        boolean horiz = true, placed = false;
        Ship(int l, int x, int y) { this.len = l; this.x = x; this.y = y; }
//vykresleni lodi
        void draw(GraphicsContext gc) {
            gc.setFill(Color.GRAY);
            gc.setStroke(Color.BLACK);
            gc.fillRect(x + 2, y + 2, (horiz ? len * TILE_SIZE : TILE_SIZE) - 4, (horiz ? TILE_SIZE : len * TILE_SIZE) - 4);
            gc.strokeRect(x + 2, y + 2, (horiz ? len * TILE_SIZE : TILE_SIZE) - 4, (horiz ? TILE_SIZE : len * TILE_SIZE) - 4);
        }

//kontrola potopeni lodi
        boolean isSunk(int[][] hits) {
            int sx = (x - OFFSET_X) / TILE_SIZE;
            int sy = (y - OFFSET_Y) / TILE_SIZE;
            for (int i = 0; i < len; i++) {
                int r = horiz ? sy : sy + i;
                int c = horiz ? sx + i : sx;
                if (hits[r][c] != 2) return false;
            }
            return true;
        }
    }

    public static void main(String[] args) { launch(args); }
}