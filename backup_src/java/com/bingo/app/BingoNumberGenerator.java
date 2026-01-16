package com.bingo.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BingoNumberGenerator {

    private List<Integer> numbers;
    private int index = 0;

    public BingoNumberGenerator() {
        numbers = new ArrayList<>();

        // Add numbers 1 to 75
        for (int i = 1; i <= 75; i++) {
            numbers.add(i);
        }

        // Shuffle so they come out in random order
        Collections.shuffle(numbers);
    }

    public boolean hasNext() {
        return index < numbers.size();
    }

    public int getNextNumber() {
        if (!hasNext()) {
            return -1; // no more numbers
        }
        return numbers.get(index++);
    }
}

