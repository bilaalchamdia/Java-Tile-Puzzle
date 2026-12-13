import java.util.Random;
import java.util.ArrayList;

public class Game
{
    private static final Random rand = new Random();
    private Grid grid;
    private int score;
    private int[][] previousGrid = null;
    private int previousScore = 0;

    public Game()
    {
        grid = new Grid(4);
        int placed = 0;
        while (placed < 2) {
            int r = rand.nextInt(4);
            int c = rand.nextInt(4);
            if (grid.getTile(r, c) == 0) {
                grid.setTile(r, c, 2);
                placed++;
            }
        }
    }

    // Returns true if any tile equals 2048
    public boolean hasWon()
    {
        for (int r = 0; r < grid.getSize(); r++)
            for (int c = 0; c < grid.getSize(); c++)
                if (grid.getTile(r, c) == 2048) return true;
        return false;
    }

    // Returns true if the board is full and no merges are possible
    public boolean isGameOver()
    {
        for (int r = 0; r < grid.getSize(); r++)
            for (int c = 0; c < grid.getSize(); c++)
                if (grid.getTile(r, c) == 0) return false;

        for (int r = 0; r < grid.getSize(); r++)
            for (int c = 0; c < grid.getSize(); c++) {
                int val = grid.getTile(r, c);
                if (r + 1 < grid.getSize() && grid.getTile(r + 1, c) == val) return false;
                if (c + 1 < grid.getSize() && grid.getTile(r, c + 1) == val) return false;
            }
        return true;
    }

    // Restores the grid to the state before the last move
    public boolean undo()
    {
        if (previousGrid == null) return false;
        for (int r = 0; r < grid.getSize(); r++)
            for (int c = 0; c < grid.getSize(); c++)
                grid.setTile(r, c, previousGrid[r][c]);
        score = previousScore;
        previousGrid = null;
        return true;
    }

    public void swapTiles(int r1, int c1, int r2, int c2)
    {
        int tmp = grid.getTile(r1, c1);
        grid.setTile(r1, c1, grid.getTile(r2, c2));
        grid.setTile(r2, c2, tmp);
    }

    public void destroyTile(int row, int col) { grid.setTile(row, col, 0); }

    public ArrayList<int[]> findFreeSpaces()
    {
        ArrayList<int[]> coords = new ArrayList<>();
        for (int i = 0; i < grid.getSize(); i++)
            for (int j = 0; j < grid.getSize(); j++)
                if (grid.getTile(i, j) == 0)
                    coords.add(new int[]{i, j});
        return coords;
    }

    // Spawns a 2 or 4 tile in a random empty cell
    public void spawnTile()
    {
        ArrayList<int[]> free = findFreeSpaces();
        if (free.isEmpty()) return;
        int[] loc = free.get(rand.nextInt(free.size()));
        grid.setTile(loc[0], loc[1], rand.nextBoolean() ? 2 : 4);
    }

    public int getScore() { return score; }
    public Grid getGrid() { return grid; }

    public boolean moveUp()    { saveState(); boolean m = false; for (int c=0;c<4;c++) if(slideColUp(c))    m=true; return m; }
    public boolean moveDown()  { saveState(); boolean m = false; for (int c=0;c<4;c++) if(slideColDown(c))  m=true; return m; }
    public boolean moveLeft()  { saveState(); boolean m = false; for (int r=0;r<4;r++) if(slideRowLeft(r))  m=true; return m; }
    public boolean moveRight() { saveState(); boolean m = false; for (int r=0;r<4;r++) if(slideRowRight(r)) m=true; return m; }

    private void saveState()
    {
        previousGrid = new int[grid.getSize()][grid.getSize()];
        for (int r = 0; r < grid.getSize(); r++)
            for (int c = 0; c < grid.getSize(); c++)
                previousGrid[r][c] = grid.getTile(r, c);
        previousScore = score;
    }

    private boolean slideColUp(int col)
    {
        boolean moved = false;
        boolean[] merged = new boolean[4];
        for (int row = 0; row < 3; row++) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                for (int t = row + 1; t < 4; t++) {
                    int next = grid.getTile(t, col);
                    if (next == 0) continue;
                    if (next == val && !merged[row]) {
                        grid.setTile(row, col, val * 2);
                        score += val * 2;
                        grid.setTile(t, col, 0);
                        merged[row] = true;
                        moved = true;
                    }
                    break;
                }
            }
        }
        int insert = 0;
        for (int row = 0; row < 4; row++) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                if (row != insert) { grid.setTile(insert, col, val); grid.setTile(row, col, 0); moved = true; }
                insert++;
            }
        }
        return moved;
    }

    private boolean slideColDown(int col)
    {
        boolean moved = false;
        boolean[] merged = new boolean[4];
        for (int row = 3; row >= 1; row--) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                for (int t = row - 1; t >= 0; t--) {
                    int next = grid.getTile(t, col);
                    if (next == 0) continue;
                    if (next == val && !merged[row]) {
                        grid.setTile(row, col, val * 2);
                        score += val * 2;
                        grid.setTile(t, col, 0);
                        merged[row] = true;
                        moved = true;
                    }
                    break;
                }
            }
        }
        int insert = 3;
        for (int row = 3; row >= 0; row--) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                if (row != insert) { grid.setTile(insert, col, val); grid.setTile(row, col, 0); moved = true; }
                insert--;
            }
        }
        return moved;
    }

    private boolean slideRowLeft(int row)
    {
        boolean moved = false;
        boolean[] merged = new boolean[4];
        for (int col = 0; col < 3; col++) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                for (int t = col + 1; t < 4; t++) {
                    int next = grid.getTile(row, t);
                    if (next == 0) continue;
                    if (next == val && !merged[col]) {
                        grid.setTile(row, col, val * 2);
                        score += val * 2;
                        grid.setTile(row, t, 0);
                        merged[col] = true;
                        moved = true;
                    }
                    break;
                }
            }
        }
        int insert = 0;
        for (int col = 0; col < 4; col++) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                if (col != insert) { grid.setTile(row, insert, val); grid.setTile(row, col, 0); moved = true; }
                insert++;
            }
        }
        return moved;
    }

    private boolean slideRowRight(int row)
    {
        boolean moved = false;
        boolean[] merged = new boolean[4];
        for (int col = 3; col >= 1; col--) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                for (int t = col - 1; t >= 0; t--) {
                    int next = grid.getTile(row, t);
                    if (next == 0) continue;
                    if (next == val && !merged[col]) {
                        grid.setTile(row, col, val * 2);
                        score += val * 2;
                        grid.setTile(row, t, 0);
                        merged[col] = true;
                        moved = true;
                    }
                    break;
                }
            }
        }
        int insert = 3;
        for (int col = 3; col >= 0; col--) {
            int val = grid.getTile(row, col);
            if (val != 0) {
                if (col != insert) { grid.setTile(row, insert, val); grid.setTile(row, col, 0); moved = true; }
                insert--;
            }
        }
        return moved;
    }
}