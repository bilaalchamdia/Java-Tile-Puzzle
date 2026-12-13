import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;

public class AnimationHandler
{
    private static final long ANIM_MS   = 120;
    private static final int  GRID_SIZE = Animation.GRID_SIZE;
    private static final int  CELL_SIZE = Animation.CELL_SIZE;
    private static final int  GAP       = Animation.GAP;

    public static class AnimTile
    {
        int value;
        double startX, startY, endX, endY;

        AnimTile(int value, double startX, double startY, double endX, double endY)
        {
            this.value  = value;
            this.startX = startX;
            this.startY = startY;
            this.endX   = endX;
            this.endY   = endY;
        }
    }

    // Runs the sliding animation for a set of tiles
    public void play(GraphicsContext gc, ArrayList<AnimTile> tiles, Game game, boolean[] animating)
    {
        animating[0] = true;
        long[] startTime = {-1};

        AnimationTimer timer = new AnimationTimer()
        {
            @Override
            public void handle(long now)
            {
                if (startTime[0] < 0) startTime[0] = now;
                double t    = Math.min((now - startTime[0]) / 1_000_000.0 / ANIM_MS, 1.0);
                double ease = 1 - (1 - t) * (1 - t);

                Animation.drawEmptyGrid(gc);
                for (AnimTile tile : tiles) {
                    double x = tile.startX + (tile.endX - tile.startX) * ease;
                    double y = tile.startY + (tile.endY - tile.startY) * ease;
                    Animation.drawTile(gc, tile.value, x, y);
                }

                if (t >= 1.0) {
                    stop();
                    animating[0] = false;
                    Animation.drawStaticGrid(gc, game.getGrid());
                }
            }
        };
        timer.start();
    }

    // Builds the list of tiles to animate based on before/after grid state
    public ArrayList<AnimTile> buildAnimTiles(int[][] before, int[][] after, String dir)
    {
        ArrayList<AnimTile> list    = new ArrayList<>();
        boolean[][] claimed = new boolean[GRID_SIZE][GRID_SIZE];

        int[] rows = order(GRID_SIZE, dir.equals("down"));
        int[] cols = order(GRID_SIZE, dir.equals("right"));

        for (int r : rows) {
            for (int c : cols) {
                int destVal = after[r][c];
                if (destVal == 0) continue;
                int[] src = findSource(before, claimed, destVal, r, c, dir);
                if (src == null) continue;
                claimed[src[0]][src[1]] = true;
                list.add(new AnimTile(destVal,
                    cellPixel(src[1]), cellPixel(src[0]),
                    cellPixel(c),      cellPixel(r)));
            }
        }
        return list;
    }

    private int[] findSource(int[][] before, boolean[][] claimed,
                             int value, int destRow, int destCol, String dir)
    {
        int size = GRID_SIZE;
        if (dir.equals("left")) {
            for (int c = destCol; c < size; c++)
                if (!claimed[destRow][c] && before[destRow][c] == value) return new int[]{destRow, c};
        } else if (dir.equals("right")) {
            for (int c = destCol; c >= 0; c--)
                if (!claimed[destRow][c] && before[destRow][c] == value) return new int[]{destRow, c};
        } else if (dir.equals("up")) {
            for (int r = destRow; r < size; r++)
                if (!claimed[r][destCol] && before[r][destCol] == value) return new int[]{r, destCol};
        } else if (dir.equals("down")) {
            for (int r = destRow; r >= 0; r--)
                if (!claimed[r][destCol] && before[r][destCol] == value) return new int[]{r, destCol};
        }
        return null;
    }

    private int[] order(int size, boolean reverse)
    {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++)
            arr[i] = reverse ? size - 1 - i : i;
        return arr;
    }

    private static double cellPixel(int index) { return index * CELL_SIZE + GAP; }
}