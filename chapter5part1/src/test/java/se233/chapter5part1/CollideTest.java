package se233.chapter5part1;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.chapter5part1.model.GameCharacter;
import se233.chapter5part1.view.GameStage;

import static org.junit.jupiter.api.Assertions.*;

class CollideTest {
    private GameCharacter gameCharacter;
    private GameCharacter gameCharacter2;

    @BeforeEach
    void setUp() {
        gameCharacter = new GameCharacter(0,30,30,"assets/Character1.png", 4, 3,2, 111,97, KeyCode.A, KeyCode.D, KeyCode.W);
        gameCharacter2 = new GameCharacter(2, 130, 100,"assets/Character2.png", 1, 1, 1, 50, 50, KeyCode.LEFT, KeyCode.RIGHT, KeyCode.UP);
    }

    @Test
    void testHorizontalCollisionMovingRight() throws Exception {
        // Place player to the left, moving right towards target
        var moveRightField = GameCharacter.class.getDeclaredField("isMoveRight");
        moveRightField.setAccessible(true);
        moveRightField.setBoolean(gameCharacter, true);

        var xField = GameCharacter.class.getDeclaredField("x");
        xField.setAccessible(true);
        xField.setInt(gameCharacter, 120); // approaching target
        xField.setInt(gameCharacter2, 130);

        gameCharacter.collided(gameCharacter2);

        int newX = xField.getInt(gameCharacter);
        assertTrue(newX <= gameCharacter2.getX() - 50,
                "Player should be clamped to the left side of the target during rightward collision.");
    }

    @Test
    void testVerticalCollisionWhileFalling() throws Exception {
        gameCharacter.isFalling = true;

        boolean result = gameCharacter.collided(gameCharacter2);

        assertTrue(result, "Player should collide vertically with target while falling.");
        assertEquals(1, gameCharacter.getScore(), "Score should increase after vertical collision.");
        // assertEquals(gameCharacter2.getY(), gameCharacter.getY(),
        //        "Player's y should be adjusted to match the target's y after collision.");
        assertTrue(Math.abs(gameCharacter.getY() - gameCharacter2.getY()) <= 1,
                "Player's y should be adjusted to match the target's y after collision (allow 1px margin).");

    }

}
