package com.bingo.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BingoNumberGenerator {

    private List<Integer> numbers;
    private int index = 0;
    private final Random rnd = new Random();

    public BingoNumberGenerator() {
        reset();
    }

    public synchronized void reset() {
        numbers = new ArrayList<>();
        for (int i = 1; i <= 75; i++) numbers.add(i);
        Collections.shuffle(numbers, rnd);
        index = 0;
    }

    public synchronized boolean hasNext() {
        return index < numbers.size();
    }

    public synchronized int getNextNumber() {
        if (!hasNext()) return -1;
        return numbers.get(index++);
    }

    // peek next number without advancing (for POWERUP:PEEK)
    public synchronized int peekNext() {
        if (!hasNext()) return -1;
        return numbers.get(index);
    }

    // optionally allow injecting randomness (for double-call round)
    public synchronized int getRandomRemaining() {
    List<Integer> remaining = new ArrayList<>();
    for (int i = index; i < numbers.size(); i++) {
        remaining.add(numbers.get(i));
    }
    if (remaining.isEmpty()) return -1;
    return remaining.get(rnd.nextInt(remaining.size()));
}

}
