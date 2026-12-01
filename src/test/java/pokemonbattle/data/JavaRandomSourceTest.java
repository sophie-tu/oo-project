package pokemonbattle.data;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class JavaRandomSourceTest {
    private static final long SEED = 42L;
    private static final int BOUND = 10;

    @Test
    void returnsSameNumberAsSeededRandom() {
        RandomSource source = new JavaRandomSource(new Random(SEED));
        int expected = new Random(SEED).nextInt(BOUND);
        int actual = source.nextInt(BOUND);
        assertEquals(expected, actual);
    }

    @Test
    void defaultConstructorStaysWithinBound() {
        RandomSource source = new JavaRandomSource();
        int value = source.nextInt(BOUND);
        assertTrue(value >= 0 && value < BOUND);
    }
}
