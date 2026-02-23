package game2048;

import java.util.Formatter;
import java.util.Observable;


/** The state of a game of 2048.
 *  @author phainonYU2367
 */
public class Model extends Observable {
    /** Current contents of the board. */
    private Board board;
    /** Current score. */
    private int score;
    /** Maximum score so far.  Updated when game ends. */
    private int maxScore;
    /** True iff game is ended. */
    private boolean gameOver;

    /* Coordinate System: column C, row R of the board (where row 0,
     * column 0 is the lower-left corner of the board) will correspond
     * to board.tile(c, r).  Be careful! It works like (x, y) coordinates.
     */

    /** Largest piece value. */
    public static final int MAX_PIECE = 2048;

    /** A new 2048 game on a board of size SIZE with no pieces
     *  and score 0. */
    public Model(int size) {
        board = new Board(size);
        score = maxScore = 0;
        gameOver = false;
    }

    /** A new 2048 game where RAWVALUES contain the values of the tiles
     * (0 if null). VALUES is indexed by (row, col) with (0, 0) corresponding
     * to the bottom-left corner. Used for testing purposes. */
    public Model(int[][] rawValues, int score, int maxScore, boolean gameOver) {
        int size = rawValues.length;
        board = new Board(rawValues, score);
        this.score = score;
        this.maxScore = maxScore;
        this.gameOver = gameOver;
    }

    /** Return the current Tile at (COL, ROW), where 0 <= ROW < size(),
     *  0 <= COL < size(). Returns null if there is no tile there.
     *  Used for testing. Should be deprecated and removed.
     *  */
    public Tile tile(int col, int row) {
        return board.tile(col, row);
    }

    /** Return the number of squares on one side of the board.
     *  Used for testing. Should be deprecated and removed. */
    public int size() {
        return board.size();
    }

    /** Return true iff the game is over (there are no moves, or
     *  there is a tile with value 2048 on the board). */
    public boolean gameOver() {
        checkGameOver();
        if (gameOver) {
            maxScore = Math.max(score, maxScore);
        }
        return gameOver;
    }

    /** Return the current score. */
    public int score() {
        return score;
    }

    /** Return the current maximum game score (updated at end of game). */
    public int maxScore() {
        return maxScore;
    }

    /** Clear the board to empty and reset the score. */
    public void clear() {
        score = 0;
        gameOver = false;
        board.clear();
        setChanged();
    }

    /** Add TILE to the board. There must be no Tile currently at the
     *  same position. */
    public void addTile(Tile tile) {
        board.addTile(tile);
        checkGameOver();
        setChanged();
    }

    /** Tilt the board toward SIDE. Return true iff this changes the board.
     *
     * 1. If two Tile objects are adjacent in the direction of motion and have
     *    the same value, they are merged into one Tile of twice the original
     *    value and that new value is added to the score instance variable
     * 2. A tile that is the result of a merge will not merge again on that
     *    tilt. So each move, every tile will only ever be part of at most one
     *    merge (perhaps zero).
     * 3. When three adjacent tiles in the direction of motion have the same
     *    value, then the leading two tiles in the direction of motion merge,
     *    and the trailing tile does not.
     * */

    private int[] getValues(int col){
        int[] values = new int[this.size()];
        int size = this.size();
        for (int row = 0; row < size; row += 1){
            if (this.board.tile(col,row) != null)
                values[row] = this.board.tile(col, row).value();
            else
                values[row] = -1;
        }
        return values;
    }

    private int[] getPos(int col){
        /** Helper method that returns an int array that consists all the
         *  position that the tiles are moving to.
         */
        int size = this.size();
        int[] values = getValues(col);

        int[] pos = new int[size];
        int count = size - 1;

        for (int i = size - 1; i >= 0; i -= 1){
            if (values[i] == -1){
                pos[i] = -1;
                continue;
            }else{
                boolean changed = false;
                for (int idx = i - 1; idx >= 0; idx -= 1){
                    if (values[idx] == -1){
                        pos[idx] = -1;
                        continue;
                    }
                    if (values[idx] != values[i]){
                        pos[i] = count;
                        count -= 1;
                        changed = true;
                        break;
                    } else {
                        this.score += 2*values[i];
                        pos[idx] = pos[i] = count;
                        count -= 1;
                        i = idx;
                        changed = true;
                        break;
                    }
                }
                if (!changed){
                    pos[i] = count;
                    count -= 1;
                }
            }
        }

        return pos;
    }

    private boolean tiltMove(int col, int[] pos){
        /** Helper method that move all the tiles to the correct place
         *  the array pos has revealed.
         */
        boolean changed = false;
        int size = this.size();
        for (int i = size - 1; i >= 0; i -= 1){
            if (pos[i] == -1) continue;
            else{
                Tile tile = this.board.tile(col, i);
                this.board.move(col, pos[i], tile);
                if (pos[i] != i) {
                    changed = true;
                }
            }
        }
        return changed;
    }

    public boolean tilt(Side side) {
        boolean changed;
        changed = false;

        // TODO: Modify this.board (and perhaps this.score) to account
        // for the tilt to the Side SIDE. If the board changed, set the
        // changed local variable to true.
        this.board.setViewingPerspective(side);
        for (int col = 0; col < this.size(); col += 1){
            int[] pos = getPos(col);
            changed = tiltMove(col, pos) || changed;
        }
        this.board.setViewingPerspective(Side.NORTH);

        checkGameOver();
        if (changed) {
            setChanged();
        }
        return changed;
    }

    /** Checks if the game is over and sets the gameOver variable
     *  appropriately.
     */
    private void checkGameOver() {
        gameOver = checkGameOver(board);
    }

    /** Determine whether game is over. */
    private static boolean checkGameOver(Board b) {
        return maxTileExists(b) || !atLeastOneMoveExists(b);
    }

    /** Returns true if at least one space on the Board is empty.
     *  Empty spaces are stored as null.
     * */
    public static boolean emptySpaceExists(Board b) {
        // TODO: Fill in this function.
        for (Tile tile:b){
            if (tile == null) return true;
        }
        return false;
    }

    /**
     * Returns true if any tile is equal to the maximum valid value.
     * Maximum valid value is given by MAX_PIECE. Note that
     * given a Tile object t, we get its value with t.value().
     */
    public static boolean maxTileExists(Board b) {
        // TODO: Fill in this function.
        for (Tile tile : b){
            if (tile != null && tile.value() == MAX_PIECE) return true;
        }
        return false;
    }

    private static boolean equalCheckHelper(Board b, int value, int row, int col){
        //** Returns true if the tile value on (row, col) is equal to value */
        int size = b.size();
        if (row < 0 || row >= size || col < 0 || col >= size || b.tile(col, row) == null) return false;
        return b.tile(col, row).value() == value;
    }

    private static boolean equalChecker(Board board, int row, int col){
        if (board.tile(col, row) == null) return false;
        int value = board.tile(col, row).value();
        int[][] adjacent = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        for (int[] adj : adjacent){
            if (equalCheckHelper(board, value, row + adj[0], col + adj[1])) return true;
        }
        return false;
    }

    /**
     * Returns true if there are any valid moves on the board.
     * There are two ways that there can be valid moves:
     * 1. There is at least one empty space on the board.
     * 2. There are two adjacent tiles with the same value.
     */
    public static boolean atLeastOneMoveExists(Board b) {
        // TODO: Fill in this function.
        if (emptySpaceExists(b)) return true;
        int size = b.size();
        for (int row = 0; row < size; row += 1){
            for (int col = 0; col < size; col += 1){
                if (equalChecker(b, row, col)) return true;
            }
        }
        return false;
    }


    @Override
     /** Returns the model as a string, used for debugging. */
    public String toString() {
        Formatter out = new Formatter();
        out.format("%n[%n");
        for (int row = size() - 1; row >= 0; row -= 1) {
            for (int col = 0; col < size(); col += 1) {
                if (tile(col, row) == null) {
                    out.format("|    ");
                } else {
                    out.format("|%4d", tile(col, row).value());
                }
            }
            out.format("|%n");
        }
        String over = gameOver() ? "over" : "not over";
        out.format("] %d (max: %d) (game is %s) %n", score(), maxScore(), over);
        return out.toString();
    }

    @Override
    /** Returns whether two models are equal. */
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        } else if (getClass() != o.getClass()) {
            return false;
        } else {
            return toString().equals(o.toString());
        }
    }

    @Override
    /** Returns hash code of Model’s string. */
    public int hashCode() {
        return toString().hashCode();
    }
}
