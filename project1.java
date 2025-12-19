/*
 * Author: write your name here
 * Email:    hwang2586@wisc.edu
 * Course: CS200, Fall 2025
 * Assignment: Project1
 */

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Implements a simple console-based Minesweeper game. The game board is
 * represented as a 2D character array that interleaves cell contents with
 * grid separators so that the board can be printed directly for the user.
 * <p>Bugs: none known
 *
 * @author Donny Wang
 */
public class project1 {

    /**
     * Represents a Minesweeper board that can be displayed, updated based on
     * user input, and checked for a win or loss condition.
     * <p>Bugs: none known
     *
     * @author Donny Wang
     */
    public static class Board {

        /** Number of logical rows of cells (not counting grid lines). */
        static final int ROW_NUMBER = 9;

        /** Number of logical columns of cells (not counting grid lines). */
        static final int COL_NUMBER = 15;

        /** Number of mines that are randomly placed on the board. */
        static final int MINES_NUMBER = 15;

        /**
         * 2D board of characters. Grid separators use '-' and '|', unopened
         * cells use '*', opened cells show the number of neighboring mines,
         * and mines are internally marked as 'M'.
         */
        char[][] board;

        /**
         * Tracks whether each logical cell has been opened by the player.
         * Only coordinates where both row and column indices are odd represent
         * valid cells.
         */
        boolean[][] opened;

        /**
         * Tracks whether each logical cell has been flagged by the player as
         * potentially containing a mine.
         */
        boolean[][] flag;

        /**
         * Constructs a new board by creating the grid, initializing all cells
         * as unopened, and then randomly placing mines without duplication.
         * <p>The algorithm performs the following steps:
         * 1) Allocate the board, opened, and flag arrays sized for the grid
         *    lines and cell coordinates.
         * 2) Fill the board with '-' and '|' as separators and '*' at each
         *    logical cell position.
         * 3) Randomly generate mine coordinates on odd indices representing
         *    logical cells, avoiding duplicate locations.
         * 4) Mark each chosen mine position in the board array with 'M'.
         */
        public Board() {
            this.opened = new boolean[ROW_NUMBER * 2 + 1][COL_NUMBER * 2 + 1];
            this.board = new char[ROW_NUMBER * 2 + 1][COL_NUMBER * 2 + 1];
            this.flag = new boolean[ROW_NUMBER * 2 + 1][COL_NUMBER * 2 + 1];

            for (int i = 0; i < this.board.length; i++) {
                for (int j = 0; j < this.board[i].length; j++) {
                    if (i % 2 == 0) {
                        this.board[i][j] = '-';
                    } else {
                        if (j % 2 == 0) {
                            this.board[i][j] = '|';
                        } else {
                            this.board[i][j] = '*';
                        }
                    }
                }
            }

            Random rand = new Random();
            ArrayList<int[]> minePositions = new ArrayList<int[]>();

            for (int i = 0; i < MINES_NUMBER; i++) {
                int mineRow = (rand.nextInt(ROW_NUMBER) * 2) + 1;
                int mineCol = (rand.nextInt(COL_NUMBER) * 2) + 1;
                int[] singleMinePosition = {mineRow, mineCol};

                boolean duplicate = false;

                for (int k = 0; k < minePositions.size(); k++) {
                    int row = minePositions.get(k)[0];
                    int col = minePositions.get(k)[1];

                    if (singleMinePosition[0] == row
                            && singleMinePosition[1] == col) {
                        duplicate = true;
                        break;
                    }
                }

                if (duplicate) {
                    i--;
                    continue;
                }

                minePositions.add(singleMinePosition);
            }

            for (int i = 0; i < minePositions.size(); i++) {
                int row = minePositions.get(i)[0];
                int col = minePositions.get(i)[1];
                this.board[row][col] = 'M';
            }
        }

        /**
         * Counts the number of mines in all eight neighboring cells surrounding
         * the specified board position.
         * <p>The algorithm performs the following steps:
         * 1) Construct a list of the eight neighbor coordinates that are two
         *    indices away horizontally, vertically, and diagonally.
         * 2) For each neighbor, skip coordinates that fall outside the board
         *    boundaries.
         * 3) For valid neighbors, increment the count whenever a mine ('M') is
         *    found in the board.
         * 4) Return the final count of neighboring mines.
         *
         * @param pointPosition a 2-element array {row, col} using the board's
         *                      internal indexing, where both indices should be
         *                      odd for a cell
         * @return the number of mines adjacent to the specified position
         */
        public int mineDetector(int[] pointPosition) {
            int surroundMineNumber = 0;

            int[][] surroundPosition = {
                    {pointPosition[0] - 2, pointPosition[1]},       // Up
                    {pointPosition[0] + 2, pointPosition[1]},       // Down
                    {pointPosition[0], pointPosition[1] - 2},       // Left
                    {pointPosition[0], pointPosition[1] + 2},       // Right
                    {pointPosition[0] - 2, pointPosition[1] - 2},   // Up-left
                    {pointPosition[0] - 2, pointPosition[1] + 2},   // Up-right
                    {pointPosition[0] + 2, pointPosition[1] - 2},   // Down-left
                    {pointPosition[0] + 2, pointPosition[1] + 2}    // Down-right
            };

            for (int i = 0; i < surroundPosition.length; i++) {
                int row = surroundPosition[i][0];
                int col = surroundPosition[i][1];

                if (row < 0 || col < 0 || row >= this.board.length
                        || col >= this.board[0].length) {
                    continue;
                }

                if (this.board[row][col] == 'M') {
                    surroundMineNumber++;
                }
            }

            return surroundMineNumber;
        }

        /**
         * Recursively opens the specified cell and, if it has zero neighboring
         * mines, opens all reachable neighboring cells with zero neighboring
         * mines as in standard Minesweeper behavior.
         * <p>The algorithm performs the following steps:
         * 1) Validate that the position is inside the board, is a cell
         *    coordinate (odd row and column), is not already opened, and is
         *    not a mine.
         * 2) Mark the cell as opened.
         * 3) Use {@link #mineDetector(int[])} to count neighboring mines and
         *    write this count as a digit character into the board.
         * 4) If the count is greater than zero, stop recursion at this cell.
         * 5) If the count is zero, recursively call this method on all eight
         *    neighboring cell coordinates to perform a flood-fill expansion.
         *
         * @param position a 2-element array {row, col} using the board's
         *                 internal indexing, where both indices should be odd
         *                 for a cell
         */
        public void openCell(int[] position) {
            int row = position[0];
            int col = position[1];

            if (row < 0 || col < 0 || row >= this.board.length
                    || col >= this.board[0].length
                    || row % 2 == 0 || col % 2 == 0
                    || this.opened[row][col]
                    || this.board[row][col] == 'M') {
                return;
            }

            this.opened[row][col] = true;
            int clickMineNumber = mineDetector(position);
            this.board[row][col] = (char) ('0' + clickMineNumber);

            // Base case: stop recursion when at least one neighbor is a mine.
            if (clickMineNumber > 0) {
                return;
            }

            int[][] surroundPosition = {
                    {row - 2, col},       // Up
                    {row + 2, col},       // Down
                    {row, col - 2},       // Left
                    {row, col + 2},       // Right
                    {row - 2, col - 2},   // Up-left
                    {row - 2, col + 2},   // Up-right
                    {row + 2, col - 2},   // Down-left
                    {row + 2, col + 2}    // Down-right
            };

            for (int i = 0; i < surroundPosition.length; i++) {
                int nextRow = surroundPosition[i][0];
                int nextCol = surroundPosition[i][1];
                int[] nextPosition = {nextRow, nextCol};
                openCell(nextPosition);
            }
        }

        /**
         * Processes a left-click action from the user by reading a row and
         * column, translating them to internal board coordinates, and opening
         * the chosen cell. If a mine is clicked, the method signals that the
         * game is over.
         * <p>The algorithm performs the following steps:
         * 1) Prompt the user for a 1-based row and column index.
         * 2) Translate these indices into internal grid coordinates where both
         *    row and column become odd numbers.
         * 3) Check whether the clicked position contains a mine; if so,
         *    display a message and report that the game is over.
         * 4) If the cell is not a mine, call {@link #openCell(int[])} to
         *    reveal it (and possibly neighboring cells).
         *
         * @param input a {@link Scanner} used to read the user's row and
         *              column choices
         * @return {@code true} if the user clicked on a mine and the game
         *         should end, or {@code false} otherwise
         */
        public boolean leftClick(Scanner input) {
            System.out.println("Enter the row you want to click: ");
            int clickRow = input.nextInt();

            System.out.println("Enter the column you want to click: ");
            int clickCol = input.nextInt();

            int[] clickPosition = {clickRow * 2 - 1, clickCol * 2 - 1};

            int row = clickPosition[0];
            int col = clickPosition[1];

            if (this.board[row][col] == 'M') {
                System.out.println("Boom! You clicked a mine!");
                return true;
            }

            openCell(clickPosition);
            return false;
        }

        /**
         * Processes a right-click action from the user by reading a row and
         * column, translating them to internal coordinates, and toggling a
         * flag at that position to mark a suspected mine.
         * <p>The algorithm performs the following steps:
         * 1) Prompt the user for a 1-based row and column index.
         * 2) Translate these indices into internal grid coordinates where both
         *    row and column become odd numbers.
         * 3) Set the corresponding entry in the {@code flag} array to
         *    {@code true} to indicate a flagged cell.
         *
         * @param input a {@link Scanner} used to read the user's row and
         *              column choices
         */
        public void rightClick(Scanner input) {
            System.out.println("Enter the row you want to click: ");
            int clickRow = input.nextInt();

            System.out.println("Enter the column you want to click: ");
            int clickCol = input.nextInt();

            int[] clickPosition = {clickRow * 2 - 1, clickCol * 2 - 1};

            int row = clickPosition[0];
            int col = clickPosition[1];

            this.flag[row][col] = true;
        }

        /**
         * Prints the current state of the board as visible to the player,
         * showing grid separators, unopened cells, opened cells, and flags.
         * Mines remain hidden until the game ends.
         * <p>The algorithm performs the following steps:
         * 1) Iterate over every position in the board's 2D grid.
         * 2) For separator characters ('|' or '-'), print them directly.
         * 3) For cell positions, print 'F' if flagged, the stored character if
         *    the cell is opened, or '*' if the cell is still hidden.
         * 4) Print a newline after each row to maintain the grid layout.
         */
        public void printForPlayer() {
            for (int i = 0; i < this.board.length; i++) {
                for (int j = 0; j < this.board[i].length; j++) {
                    char currentKey = this.board[i][j];

                    if (currentKey == '|' || currentKey == '-') {
                        System.out.print(currentKey);
                        continue;
                    }

                    if (this.flag[i][j]) {
                        System.out.print('F');
                    } else if (this.opened[i][j]) {
                        System.out.print(currentKey);
                    } else {
                        System.out.print('*');
                    }
                }
                System.out.println();
            }
        }

        /**
         * Determines whether the player has opened all non-mine cells on the
         * board, which corresponds to winning the game.
         * <p>The algorithm performs the following steps:
         * 1) Iterate over every coordinate in the {@code opened} array.
         * 2) Skip positions that do not correspond to logical cells
         *    (even row or column indices).
         * 3) For each logical cell, check whether it is a mine; if not, verify
         *    that it is marked as opened.
         * 4) If any non-mine cell is still unopened, return {@code false};
         *    otherwise, return {@code true}.
         *
         * @return {@code true} if all non-mine cells have been opened and the
         *         player has won, or {@code false} otherwise
         */
        public boolean isWin() {

            for (int i = 0; i < this.opened.length; i++) {
                for (int j = 0; j < this.opened[i].length; j++) {

                    if (i % 2 == 0 || j % 2 == 0) {
                        continue;
                    }

                    if (this.board[i][j] != 'M' && !this.opened[i][j]) {
                        return false;
                    }
                }
            }

            return true;
        }
    }

    /**
     * Entry point of the Minesweeper application. This method sets up the
     * board and runs a loop that repeatedly asks the user for actions until
     * the game is either won or lost.
     * <p>The algorithm performs the following high-level steps:
     * 1) Create a new {@link Board} instance and a {@link Scanner} for input.
     * 2) Repeatedly print the current board and prompt the user to choose a
     *    left click or right click action.
     * 3) Apply the chosen action to the board and check whether the player
     *    has hit a mine or has opened all safe cells.
     * 4) Terminate the loop and print the final board notification when the
     *    player wins or loses, then close the input scanner.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Board board = new Board();
        Scanner input = new Scanner(System.in);
        boolean gameOver = false;

        while (!gameOver) {
            board.printForPlayer();

            System.out.println("What action do you want to take?");
            System.out.println("0 for leftClick, 1 for rightClick");
            int action = input.nextInt();

            if (action == 0) {
                boolean hitMine = board.leftClick(input);

                if (hitMine) {
                    gameOver = true;
                }
            } else if (action == 1) {
                board.rightClick(input);
            } else {
                System.out.println("Cannot identify your input. "
                        + "Please try again.");
            }

            boolean win = board.isWin();
            if (win) {
                System.out.println("You win!");
                gameOver = true;
            }
        }

        System.out.println("Game over.");

        input.close();
    }
}