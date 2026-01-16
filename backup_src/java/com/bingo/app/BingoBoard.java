package com.bingo.app;

import java.util.*;

public class BingoBoard {

    private int[][] board = new int[5][5];
    private boolean[][] marked = new boolean[5][5];

    public BingoBoard() {
        generateBoard();
    }

    // Generate a 5x5 bingo board with numbers 1–25 shuffled
    private void generateBoard() {
        List<Integer> nums = new ArrayList<>();
        for (int i = 1; i <= 25; i++) nums.add(i);

        Collections.shuffle(nums);

        int index = 0;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                board[i][j] = nums.get(index++);
                marked[i][j] = false;
            }
        }
    }

    // Mark a number when the player selects it
    public void markNumber(int num) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (board[i][j] == num) {
                    marked[i][j] = true;
                }
            }
        }
    }

    // Check if player made BINGO (row/column/diagonal)
    public boolean hasBingo() {

        // check rows
        for (int i = 0; i < 5; i++) {
            boolean rowBingo = true;
            for (int j = 0; j < 5; j++) {
                if (!marked[i][j]) rowBingo = false;
            }
            if (rowBingo) return true;
        }

        // check columns
        for (int j = 0; j < 5; j++) {
            boolean colBingo = true;
            for (int i = 0; i < 5; i++) {
                if (!marked[i][j]) colBingo = false;
            }
            if (colBingo) return true;
        }

        // check main diagonal
        boolean diag1 = true;
        for (int i = 0; i < 5; i++) {
            if (!marked[i][i]) diag1 = false;
        }
        if (diag1) return true;

        // check opposite diagonal
        boolean diag2 = true;
        for (int i = 0; i < 5; i++) {
            if (!marked[i][4 - i]) diag2 = false;
        }
        if (diag2) return true;

        return false;
    }

    public int[][] getBoard() {
        return board;
    }
}
