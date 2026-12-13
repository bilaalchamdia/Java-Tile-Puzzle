import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Animation
{
    static final int GRID_SIZE = 4;
    static final int CELL_SIZE = 60;
    static final int GAP       = 3;

    public static void drawStaticGrid(GraphicsContext gc, Grid grid)
    {
        drawEmptyGrid(gc);
        for (int row = 0; row < GRID_SIZE; row++)
            for (int col = 0; col < GRID_SIZE; col++) {
                int value = grid.getTile(row, col);
                if (value != 0) drawTile(gc, value, cellPixel(col), cellPixel(row));
            }
    }

    // Draws the background grid with square cells
    public static void drawEmptyGrid(GraphicsContext gc)
    {
        int canvasDim = GRID_SIZE * CELL_SIZE;
        gc.setFill(Color.web("#8f7a66"));
        gc.fillRect(0, 0, canvasDim, canvasDim);
        for (int row = 0; row < GRID_SIZE; row++)
            for (int col = 0; col < GRID_SIZE; col++) {
                gc.setFill(Color.web("#a39080"));
                gc.fillRect(cellPixel(col), cellPixel(row),
                    CELL_SIZE - GAP, CELL_SIZE - GAP);
            }
    }

    // Draws a single tile as a square with its value
    public static void drawTile(GraphicsContext gc, int value, double x, double y)
    {
        double w = CELL_SIZE - GAP;
        double h = CELL_SIZE - GAP;

        gc.setFill(TileColour.getBackground(value));
        gc.fillRect(x, y, w, h);

        gc.setFill(TileColour.getText(value));
        gc.setFont(Font.font("Georgia", FontWeight.BOLD, value >= 1000 ? 13 : 17));

        String text = String.valueOf(value);
        gc.fillText(text,
            x + w / 2.0 - text.length() * (value >= 1000 ? 3.8 : 5.2),
            y + h / 2.0 + 6);
    }

    public static double cellPixel(int index) { return index * CELL_SIZE + GAP; }
}