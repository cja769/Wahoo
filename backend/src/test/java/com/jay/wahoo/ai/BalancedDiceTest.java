package com.jay.wahoo.ai;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BalancedDiceTest {
    @Test
    void twelveSamplesIncludeExactlyFourEntryRepliesForEverySeat() {
        var dice = new LookaheadPolicy.MatchedDice(17);
        var random = new SplittableRandom(20261207);
        int[][] counts = new int[4][7];
        for (int sample = 0; sample < 12; sample++) {
            dice.sampleBalanced(random, sample);
            dice.reset();
            int[] opening = new int[4];
            for (int seat = 0; seat < 4; seat++) {
                opening[seat] = dice.roll(seat);
                counts[seat][opening[seat]]++;
            }
            dice.reset();
            for (int seat = 0; seat < 4; seat++) assertEquals(opening[seat], dice.roll(seat));
        }
        for (int seat = 0; seat < 4; seat++) {
            for (int face = 1; face <= 6; face++) assertEquals(2, counts[seat][face]);
            assertEquals(4, counts[seat][1] + counts[seat][6]);
        }
    }
}
