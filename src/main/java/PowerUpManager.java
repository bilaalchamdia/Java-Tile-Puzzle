public class PowerUpManager
{
    private static final int MAX_USES = 3;

    private int undoUsed    = 0;
    private int swapUsed    = 0;
    private int destroyUsed = 0;

    private boolean swapMode = false;
    private int[] swapFirst  = null;

    public boolean canUndo()    { return undoUsed    < MAX_USES; }
    public boolean canSwap()    { return swapUsed    < MAX_USES; }
    public boolean canDestroy() { return destroyUsed < MAX_USES; }

    public int undoRemaining()    { return MAX_USES - undoUsed; }
    public int swapRemaining()    { return MAX_USES - swapUsed; }
    public int destroyRemaining() { return MAX_USES - destroyUsed; }

    public boolean isSwapMode()          { return swapMode; }
    public int[]   getSwapFirst()        { return swapFirst; }
    public void    enterSwapMode()       { swapMode = true; swapFirst = null; }
    public void    setSwapFirst(int[] t) { swapFirst = t; }

    // Performs the swap and increments the use counter
    public void completeSwap(Game game, int r1, int c1, int r2, int c2)
    {
        game.swapTiles(r1, c1, r2, c2);
        swapMode  = false;
        swapFirst = null;
        swapUsed++;
    }

    // Attempts an undo, returns true if successful
    public boolean useUndo(Game game)
    {
        if (!canUndo()) return false;
        if (!game.undo()) return false;
        undoUsed++;
        return true;
    }

    // Attempts to destroy a tile, returns true if successful
    public boolean useDestroy(Game game, int row, int col)
    {
        if (!canDestroy()) return false;
        if (game.getGrid().getTile(row, col) == 0) return false;
        game.destroyTile(row, col);
        destroyUsed++;
        return true;
    }

    public void reset()
    {
        undoUsed    = 0;
        swapUsed    = 0;
        destroyUsed = 0;
        swapMode    = false;
        swapFirst   = null;
    }
}