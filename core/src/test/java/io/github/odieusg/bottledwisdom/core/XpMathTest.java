package io.github.odieusg.bottledwisdom.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XpMathTest {
    @Test
    void bottleTakesUpToTheLimit() {
        assertEquals(100, XpMath.bottleTake(250, 100));
        assertEquals(50, XpMath.bottleTake(50, 100));
        assertEquals(0, XpMath.bottleTake(0, 100));
        assertEquals(0, XpMath.bottleTake(-5, 100));
    }

    @Test
    void roomNeverGoesNegative() {
        assertEquals(100, XpMath.room(400, 500));
        assertEquals(0, XpMath.room(600, 500));
    }

    @Test
    void explosionDropUsesThePercentage() {
        assertEquals(250, XpMath.explosionDrop(500, 50));
        assertEquals(0, XpMath.explosionDrop(500, 0));
        assertEquals(500, XpMath.explosionDrop(500, 100));
        assertEquals(1, XpMath.explosionDrop(3, 50));
    }

    @Test
    void roundsFractionsLikeVanillaFurnaces() {
        assertEquals(2, XpMath.roundLikeVanilla(2.1, 0.5));
        assertEquals(3, XpMath.roundLikeVanilla(2.1, 0.05));
        assertEquals(0, XpMath.roundLikeVanilla(0, 0.0));
    }

    @Test
    void addClampsAtIntegerLimits() {
        assertEquals(Integer.MAX_VALUE, XpMath.add(Integer.MAX_VALUE, 5));
        assertEquals(7, XpMath.add(3, 4));
    }
}
