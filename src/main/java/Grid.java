public class Grid
{
    private int[][] grid;
    private int size;

    public Grid(int size)
    {
        this.size = size;
        this.grid = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = 0;
            }
        }
    }

    public int getTile(int row, int col)  { return grid[row][col]; }
    public void setTile(int row, int col, int value) { grid[row][col] = value; }
    public int getSize() { return size; }

    public int[] getRow(int row) { return grid[row].clone(); }

    public int[] getColumn(int col)
    {
        int[] column = new int[size];
        for (int row = 0; row < size; row++) {
            column[row] = grid[row][col];
        }
        return column;
    }

    public int[][] getGrid()
    {
        int[][] copy = new int[size][size];
        for (int row = 0; row < size; row++) {
            copy[row] = grid[row].clone();
        }
        return copy;
    }
}