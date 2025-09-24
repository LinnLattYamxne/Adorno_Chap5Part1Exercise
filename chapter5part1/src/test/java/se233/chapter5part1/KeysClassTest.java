package se233.chapter5part1;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.chapter5part1.model.Keys;

import static org.junit.jupiter.api.Assertions.*;

class KeysClassTest {

    private Keys keys;

    @BeforeEach
    void setUp() {
        keys = new Keys();
    }

    @Test
    void testSingleKeyPress() {
        // Initially, key is not pressed
        assertFalse(keys.isPressed(KeyCode.W));

        // Press the key
        keys.add(KeyCode.W);

        // Verify the state changed to pressed
        assertTrue(keys.isPressed(KeyCode.W));

        // Release the key
        keys.remove(KeyCode.W);

        // Verify the state is now not pressed
        assertFalse(keys.isPressed(KeyCode.W));
    }

    @Test
    void testMultipleKeysPressedSimultaneously() {
        // Press multiple keys
        keys.add(KeyCode.A);
        keys.add(KeyCode.D);
        keys.add(KeyCode.W);

        // Verify each key state
        assertTrue(keys.isPressed(KeyCode.A));
        assertTrue(keys.isPressed(KeyCode.D));
        assertTrue(keys.isPressed(KeyCode.W));

        // Release one key
        keys.remove(KeyCode.D);

        // Verify states again
        assertTrue(keys.isPressed(KeyCode.A));
        assertFalse(keys.isPressed(KeyCode.D));
        assertTrue(keys.isPressed(KeyCode.W));
    }
}
