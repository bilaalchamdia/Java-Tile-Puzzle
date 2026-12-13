import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;

public class Main extends Application
{
    private static final int GRID_SIZE  = Animation.GRID_SIZE;
    private static final int CELL_SIZE  = Animation.CELL_SIZE;
    private static final int CANVAS_DIM = GRID_SIZE * CELL_SIZE;

    private Game             game;
    private PowerUpManager   powerUps;
    private AnimationHandler animator;
    private Canvas           canvas;
    private GraphicsContext  gc;

    private boolean[] animating   = {false};
    private boolean   gameStarted = false;
    private boolean   destroyMode = false;

    private Label scoreLabel;
    private Label powerUpLabel;
    private HBox  menuSubMenu;
    private HBox  helpSubMenu;
    private StackPane centrePane;
    private GridPane  dpad;
    private VBox      splash;
    private Button restartBtn;
    private Button undoBtn;
    private Button swapBtn;
    private Button destroyBtn;

    @Override
    public void start(javafx.stage.Stage primaryStage)
    {
        game     = new Game();
        powerUps = new PowerUpManager();
        animator = new AnimationHandler();

        canvas = new Canvas(CANVAS_DIM, CANVAS_DIM);
        gc     = canvas.getGraphicsContext2D();
        Animation.drawStaticGrid(gc, game.getGrid());

        canvas.setOnMouseClicked(e -> handleCanvasClick(
            (int)(e.getX() / CELL_SIZE),
            (int)(e.getY() / CELL_SIZE)
        ));

        Button upBtn    = ButtonFactory.makeMenuBtn("▲");
        Button downBtn  = ButtonFactory.makeMenuBtn("▼");
        Button leftBtn  = ButtonFactory.makeMenuBtn("◄");
        Button rightBtn = ButtonFactory.makeMenuBtn("►");

        upBtn.setOnAction(e    -> { handleMove("up");    centrePane.requestFocus(); });
        downBtn.setOnAction(e  -> { handleMove("down");  centrePane.requestFocus(); });
        leftBtn.setOnAction(e  -> { handleMove("left");  centrePane.requestFocus(); });
        rightBtn.setOnAction(e -> { handleMove("right"); centrePane.requestFocus(); });

        dpad = new GridPane();
        dpad.setHgap(5);
        dpad.setVgap(5);
        dpad.setAlignment(Pos.CENTER);
        dpad.add(upBtn,    1, 0);
        dpad.add(leftBtn,  0, 1);
        dpad.add(downBtn,  1, 1);
        dpad.add(rightBtn, 2, 1);

        scoreLabel = new Label("Score: 0");
        scoreLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-font-family: 'Georgia';");

        undoBtn    = ButtonFactory.makePowerBtn("↩ Undo (x3)");
        swapBtn    = ButtonFactory.makePowerBtn("⇄ Swap (x3)");
        destroyBtn = ButtonFactory.makePowerBtn("✕ Destroy (x3)");

        undoBtn.setOnAction(e -> {
            if (animating[0] || !gameStarted) return;
            if (powerUps.useUndo(game)) {
                updateScore();
                Animation.drawStaticGrid(gc, game.getGrid());
                updatePowerUpButtons();
                powerUpLabel.setText("");
            } else {
                powerUpLabel.setText(!powerUps.canUndo() ? "No undos left!" : "Nothing to undo yet!");
            }
            centrePane.requestFocus();
        });

        swapBtn.setOnAction(e -> {
            if (animating[0] || !gameStarted || !powerUps.canSwap()) return;
            powerUps.enterSwapMode();
            destroyMode = false;
            powerUpLabel.setText("Swap: click the first tile");
            centrePane.requestFocus();
        });

        destroyBtn.setOnAction(e -> {
            if (animating[0] || !gameStarted || !powerUps.canDestroy()) return;
            destroyMode = true;
            powerUpLabel.setText("Destroy: click a tile to remove it");
            centrePane.requestFocus();
        });

        powerUpLabel = new Label("");
        powerUpLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7a5c4a; -fx-font-style: italic; -fx-font-family: 'Georgia';");

        HBox powerUpRow = new HBox(10, undoBtn, swapBtn, destroyBtn);
        powerUpRow.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("2048");
        titleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: #7a5c4a;");

        Label subtitleLabel = new Label("Use File to begin");
        subtitleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 13px; -fx-text-fill: #a08070;");

        splash = new VBox(10, titleLabel, subtitleLabel);
        splash.setAlignment(Pos.CENTER);

        centrePane = new StackPane(splash);
        centrePane.setAlignment(Pos.CENTER);
        centrePane.setFocusTraversable(true);

        Button startBtn = ButtonFactory.makeSubBtn("Start");
        Button quitBtn  = ButtonFactory.makeSubBtn("Quit");

        startBtn.setOnAction(e -> {
            menuSubMenu.setVisible(false);
            menuSubMenu.setManaged(false);
            startGame(powerUpRow);
            centrePane.requestFocus();
        });
        quitBtn.setOnAction(e -> Platform.exit());

        menuSubMenu = new HBox(8, startBtn, quitBtn);
        menuSubMenu.setAlignment(Pos.CENTER);
        menuSubMenu.setPadding(new Insets(0, 0, 14, 0));
        menuSubMenu.setVisible(false);
        menuSubMenu.setManaged(false);

        Button controlsBtn = ButtonFactory.makeSubBtn("Controls");
        Button aboutBtn    = ButtonFactory.makeSubBtn("About");
        controlsBtn.setOnAction(e -> showControls());
        aboutBtn.setOnAction(e -> showAbout());

        helpSubMenu = new HBox(8, controlsBtn, aboutBtn);
        helpSubMenu.setAlignment(Pos.CENTER);
        helpSubMenu.setVisible(false);
        helpSubMenu.setManaged(false);

        restartBtn = ButtonFactory.makeMenuBtn("Restart");
        restartBtn.setVisible(false);
        restartBtn.setManaged(false);
        restartBtn.setOnAction(e -> { restartGame(powerUpRow); centrePane.requestFocus(); });

        Button menuBtn = ButtonFactory.makeMenuBtn("File");
        Button helpBtn = ButtonFactory.makeMenuBtn("Help");

        menuBtn.setOnAction(e -> {
            if (gameStarted) {
                returnToMenu();
                menuSubMenu.setVisible(true);
                menuSubMenu.setManaged(true);
                centrePane.requestFocus();
                return;
            }
            boolean wasVisible = menuSubMenu.isVisible();
            closeAllSubMenus();
            if (!wasVisible) { menuSubMenu.setVisible(true); menuSubMenu.setManaged(true); }
            centrePane.requestFocus();
        });

        helpBtn.setOnAction(e -> {
            boolean wasVisible = helpSubMenu.isVisible();
            closeAllSubMenus();
            if (!wasVisible) { helpSubMenu.setVisible(true); helpSubMenu.setManaged(true); }
            centrePane.requestFocus();
        });

        HBox menuBar = new HBox(10, menuBtn, helpBtn, restartBtn);
        menuBar.setAlignment(Pos.CENTER);
        menuBar.setPadding(new Insets(10));
        menuBar.setStyle("-fx-background-color: #e8d5c4; -fx-border-color: #c09070; -fx-border-width: 1 0 0 0;");

        VBox bottomArea = new VBox(0, menuSubMenu, helpSubMenu, menuBar);
        bottomArea.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5e6d8;");
        root.setCenter(centrePane);
        root.setBottom(bottomArea);

        Scene scene = new Scene(root, CANVAS_DIM + 60, CANVAS_DIM + 220);

        scene.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("UP"))         { handleMove("up");    centrePane.requestFocus(); }
            else if (e.getCode().toString().equals("DOWN"))  { handleMove("down");  centrePane.requestFocus(); }
            else if (e.getCode().toString().equals("LEFT"))  { handleMove("left");  centrePane.requestFocus(); }
            else if (e.getCode().toString().equals("RIGHT")) { handleMove("right"); centrePane.requestFocus(); }
        });

        primaryStage.setTitle("2048");
        primaryStage.setScene(scene);
        primaryStage.show();
        centrePane.requestFocus();
    }

    private void handleCanvasClick(int col, int row)
    {
        if (!gameStarted) return;
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) return;

        if (destroyMode) {
            if (powerUps.useDestroy(game, row, col)) {
                Animation.drawStaticGrid(gc, game.getGrid());
                destroyMode = false;
                updatePowerUpButtons();
                powerUpLabel.setText("");
            } else {
                powerUpLabel.setText("That tile is already empty!");
            }
            return;
        }

        if (powerUps.isSwapMode()) {
            if (powerUps.getSwapFirst() == null) {
                powerUps.setSwapFirst(new int[]{row, col});
                powerUpLabel.setText("Swap: now click the second tile");
            } else {
                int r1 = powerUps.getSwapFirst()[0];
                int c1 = powerUps.getSwapFirst()[1];
                if (r1 == row && c1 == col) {
                    powerUpLabel.setText("Same tile — click a different one");
                    return;
                }
                powerUps.completeSwap(game, r1, c1, row, col);
                Animation.drawStaticGrid(gc, game.getGrid());
                updatePowerUpButtons();
                powerUpLabel.setText("");
            }
        }
    }

    private void startGame(HBox powerUpRow)
    {
        gameStarted = true;
        restartBtn.setVisible(true);
        restartBtn.setManaged(true);
        centrePane.getChildren().clear();
        VBox gameView = new VBox(10, scoreLabel, canvas, dpad, powerUpRow, powerUpLabel);
        gameView.setAlignment(Pos.CENTER);
        centrePane.getChildren().add(gameView);
        Animation.drawStaticGrid(gc, game.getGrid());
        updateScore();
        updatePowerUpButtons();
    }

    private void restartGame(HBox powerUpRow)
    {
        game = new Game();
        powerUps.reset();
        animating[0] = false;
        gameStarted  = true;
        destroyMode  = false;
        restartBtn.setVisible(true);
        restartBtn.setManaged(true);
        updateScore();
        Animation.drawStaticGrid(gc, game.getGrid());
        updatePowerUpButtons();
        powerUpLabel.setText("");
        centrePane.getChildren().clear();
        VBox gameView = new VBox(10, scoreLabel, canvas, dpad, powerUpRow, powerUpLabel);
        gameView.setAlignment(Pos.CENTER);
        centrePane.getChildren().add(gameView);
    }

    private void returnToMenu()
    {
        animating[0] = false;
        gameStarted  = false;
        destroyMode  = false;
        centrePane.getChildren().clear();
        centrePane.getChildren().add(splash);
        restartBtn.setVisible(false);
        restartBtn.setManaged(false);
        closeAllSubMenus();
    }

    private void closeAllSubMenus()
    {
        menuSubMenu.setVisible(false);
        menuSubMenu.setManaged(false);
        helpSubMenu.setVisible(false);
        helpSubMenu.setManaged(false);
    }

    private void updateScore() { scoreLabel.setText("Score: " + game.getScore()); }

    private void updatePowerUpButtons()
    {
        undoBtn.setText("↩ Undo (x"      + powerUps.undoRemaining()    + ")");
        swapBtn.setText("⇄ Swap (x"      + powerUps.swapRemaining()    + ")");
        destroyBtn.setText("✕ Destroy (x"+ powerUps.destroyRemaining() + ")");
        undoBtn.setDisable(!powerUps.canUndo());
        swapBtn.setDisable(!powerUps.canSwap());
        destroyBtn.setDisable(!powerUps.canDestroy());
    }

    private void handleMove(String dir)
    {
        if (animating[0] || !gameStarted || powerUps.isSwapMode() || destroyMode) return;

        Grid grid = game.getGrid();
        int  size = grid.getSize();
        int[][] before = new int[size][size];
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                before[r][c] = grid.getTile(r, c);

        boolean moved = false;
        if (dir.equals("up"))         moved = game.moveUp();
        else if (dir.equals("down"))  moved = game.moveDown();
        else if (dir.equals("left"))  moved = game.moveLeft();
        else if (dir.equals("right")) moved = game.moveRight();

        if (!moved) return;

        game.spawnTile();
        updateScore();

        int[][] after = new int[size][size];
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                after[r][c] = grid.getTile(r, c);

        ArrayList<AnimationHandler.AnimTile> tiles = animator.buildAnimTiles(before, after, dir);
        animator.play(gc, tiles, game, animating);

        if (game.hasWon())          showWinScreen();
        else if (game.isGameOver()) showLoseScreen();
    }

    private void showControls()
    {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Controls");
        alert.setHeaderText("How to play 2048");
        alert.setContentText(
            "Use arrow keys or click (▲ ▼ ◄ ►) to slide tiles.\n\n" +
            "Matching tiles merge when they collide.\n\n" +
            "Reach the 2048 tile to win!\n\n" +
            "Power-Ups (3 uses each):\n" +
            "  ↩ Undo — reverts your last move\n" +
            "  ⇄ Swap — click two tiles to swap them\n" +
            "  ✕ Destroy — click a tile to remove it"
        );
        alert.showAndWait();
    }

    private void showAbout()
    {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("2048 — The Game");
        alert.setContentText("Developed by:\n\n  Adam Abdelmeguid\n  Bilaal Chamdia\n  Farhan Ahmed\n  Haoren Wang");
        alert.showAndWait();
    }

    private void showWinScreen()
    {
        gameStarted = false;
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("You Win!");
        alert.setHeaderText("Congratulations!");
        alert.setContentText("You reached 2048! Final score: " + game.getScore() + "\n\nPress Restart to play again.");
        alert.showAndWait();
    }

    private void showLoseScreen()
    {
        gameStarted = false;
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("No more moves!");
        alert.setContentText("Final score: " + game.getScore() + "\n\nPress Restart to try again.");
        alert.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}