package com.bingo.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BingoBoard {

    private int[][] board;       // the numbers on the board
    private boolean[][] marked;  // whether a number is marked

    private static final int SIZE = 5;

    public BingoBoard() {
        board = new int[SIZE][SIZE];
        marked = new boolean[SIZE][SIZE];

        generateBoard();

        // Mark the center free space
        marked[2][2] = true;
    }

    private void generateBoard() {
        Random rnd = new Random();
        int min = 1;

        // Generate B, I, N, G, O columns
        for (int col = 0; col < SIZE; col++) {
            List<Integer> nums = new ArrayList<>();
            for (int i = 0; i < SIZE; i++) {
                nums.add(min + i);
            }
            java.util.Collections.shuffle(nums, rnd);

            for (int row = 0; row < SIZE; row++) {
                board[row][col] = nums.get(row);
            }

            min += 15; // increment min for next column
        }

        // Optional: make center free space 0
        board[2][2] = 0;
    }

    // Mark a number on the board
    public void markNumber(int num) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == num) {
                    marked[r][c] = true;
                    return;
                }
            }
        }
    }

    // Return a list of numbers that are unmarked
    public List<Integer> getUnmarkedNumbers() {
        List<Integer> list = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!marked[r][c] && board[r][c] != 0) {
                    list.add(board[r][c]);
                }
            }
        }
        return list;
    }

    // Return the full board
    public int[][] getBoard() { return board; }

    // ================= Helper methods for hasBingo =================
    private boolean hasRowBingo() {
        for (int r = 0; r < SIZE; r++) {
            boolean complete = true;
            for (int c = 0; c < SIZE; c++) {
                if (!marked[r][c]) { complete = false; break; }
            }
            if (complete) return true;
        }
        return false;
    }

    private boolean hasColBingo() {
        for (int c = 0; c < SIZE; c++) {
            boolean complete = true;
            for (int r = 0; r < SIZE; r++) {
                if (!marked[r][c]) { complete = false; break; }
            }
            if (complete) return true;
        }
        return false;
    }

    private boolean hasMainDiagonal() {
        for (int i = 0; i < SIZE; i++) {
            if (!marked[i][i]) return false;
        }
        return true;
    }

    private boolean hasOtherDiagonal() {
        for (int i = 0; i < SIZE; i++) {
            if (!marked[i][SIZE - 1 - i]) return false;
        }
        return true;
    }

    // --- SERVER-SIDE: check if bingo completed ---
    public boolean hasBingo() {
        return hasRowBingo() || hasColBingo() || hasMainDiagonal() || hasOtherDiagonal();
    }

    // --- check if all numbers are marked ---
    public boolean isFullBoardCompleted() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!marked[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }
    private boolean[] rowClaimed = new boolean[SIZE];
private boolean[] colClaimed = new boolean[SIZE];
private boolean mainDiagClaimed = false;
private boolean otherDiagClaimed = false;

// Check for NEW Bingo this round
public int countNewBingos() {
    int count = 0;
    for (int r = 0; r < SIZE; r++) {
        if (!rowClaimed[r] && marked[r][0] && marked[r][1] && marked[r][2] && marked[r][3] && marked[r][4]) {
            rowClaimed[r] = true;
            count++;
        }
    }
    for (int c = 0; c < SIZE; c++) {
        if (!colClaimed[c] && marked[0][c] && marked[1][c] && marked[2][c] && marked[3][c] && marked[4][c]) {
            colClaimed[c] = true;
            count++;
        }
    }
    if (!mainDiagClaimed && marked[0][0] && marked[1][1] && marked[2][2] && marked[3][3] && marked[4][4]) {
        mainDiagClaimed = true;
        count++;
    }
    if (!otherDiagClaimed && marked[0][4] && marked[1][3] && marked[2][2] && marked[3][1] && marked[4][0]) {
        otherDiagClaimed = true;
        count++;
    }
    return count; // number of NEW lines completed
}


    // --- CLIENT-SIDE: isCompleted() for your BingoApp ---
    public boolean isCompleted() {
        return hasBingo(); // just call server-side logic (rows, cols, diagonals)
    }

}
