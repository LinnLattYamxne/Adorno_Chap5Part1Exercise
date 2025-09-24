package se233.chapter5part1;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.chapter5part1.model.GameCharacter;
import se233.chapter5part1.view.GameStage;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class GameCharacterTest {
    Field xVelocityField, yVelocityField, yAccelerationField;
    private GameCharacter gameCharacter;

    @BeforeAll
    public static void initJfxRuntime(){
        javafx.application.Platform.startup(()-> {});
    }
    @BeforeEach
    public void setup() throws NoSuchFieldException {
        gameCharacter = new GameCharacter(0,30,30,"assets/Character1.png", 4, 3,2, 111,97, KeyCode.A, KeyCode.D, KeyCode.W);
        xVelocityField = gameCharacter.getClass().getDeclaredField("xVelocity");
        yVelocityField = gameCharacter.getClass().getDeclaredField("yVelocity");
        yAccelerationField = gameCharacter.getClass().getDeclaredField("yAcceleration");
        xVelocityField.setAccessible(true);
        yVelocityField.setAccessible(true);
        yAccelerationField.setAccessible(true);
    }
    @Test
    public void  respawn_givenNewGameCharacter_thenCoordinatesAre30_30(){
        gameCharacter.respawn();
        assertEquals(30, gameCharacter.getX(), "Initial x");
        assertEquals(30, gameCharacter.getY(), "Initial y");
    }
    @Test
    public void respawn_givenNewGameCharacter_thenScoreIs0(){
        gameCharacter.respawn();
        assertEquals(0, gameCharacter.getScore(), "Initial score");
    }
    @Test
    public void moveX_givenMoveRightOnce_thenXCoordinateIncreasedByXVelocity() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.moveRight();
        gameCharacter.moveX();
        assertEquals(30 + xVelocityField.getInt(gameCharacter), gameCharacter.getX(), "Move right x");
    }
    @Test
    public void moveY_givenTwoConsecutiveCalls_thenYVelocityIncreases() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.moveY();
        int yVelocity1 = yVelocityField.getInt(gameCharacter);
        gameCharacter.moveY();
        int yVelocity2 = yVelocityField.getInt(gameCharacter);
        assertTrue(yVelocity2 > yVelocity1, "Velocity is increasing");
    }
    @Test
    public void moveY_givenTwoConsecutiveCalls_thenYAccelerationUnchanged() throws IllegalAccessException {
        gameCharacter.respawn();
        gameCharacter.moveY();
        int yAcceleration1 = yAccelerationField.getInt(gameCharacter);
        gameCharacter.moveY();
        int yAcceleration2 = yAccelerationField.getInt(gameCharacter);
        assertTrue(yAcceleration1 == yAcceleration2, "Acceleration is not change");
    }

    @Test
    void checkReachGameWall_leftBoundary() {
        // put character past the left boundary
        gameCharacter.setX(-20);

        gameCharacter.checkReachGameWall();

        // after clamping, it should be exactly 0
        assertEquals(0, gameCharacter.getX(),
                "Character should be clamped to 0 when moving past the left boundary.");
    }

    @Test
    void checkReachGameWall_rightBoundary() {
        int stageWidth = GameStage.WIDTH;

        gameCharacter.setX(stageWidth + 20); // push beyond right
        gameCharacter.checkReachGameWall();

        int expected = stageWidth - (int) gameCharacter.getWidth(); // use the same logic as class
        assertEquals(expected, gameCharacter.getX(),
                "Character should be clamped to WIDTH - getWidth() when moving past the right boundary.");
    }

    @Test
    void jumpWhenAllowed() throws Exception {
        // Force the character into a state where it can jump
        var canJumpField = GameCharacter.class.getDeclaredField("canJump");
        canJumpField.setAccessible(true);
        canJumpField.setBoolean(gameCharacter, true);

        gameCharacter.jump();

        var yVelocityField = GameCharacter.class.getDeclaredField("yVelocity");
        yVelocityField.setAccessible(true);
        int yVelocity = yVelocityField.getInt(gameCharacter);

        var isJumpingField = GameCharacter.class.getDeclaredField("isJumping");
        isJumpingField.setAccessible(true);
        boolean isJumping = isJumpingField.getBoolean(gameCharacter);

        var isFallingField = GameCharacter.class.getDeclaredField("isFalling");
        isFallingField.setAccessible(true);
        boolean isFalling = isFallingField.getBoolean(gameCharacter);

        assertEquals(gameCharacter.yMaxVelocity, yVelocity,
                "yVelocity should be set to yMaxVelocity when jumping.");
        assertFalse(canJumpField.getBoolean(gameCharacter),
                "canJump should be false after a jump.");
        assertTrue(isJumping, "isJumping should be true after a jump.");
        assertFalse(isFalling, "isFalling should be false after a jump.");
    }

    @Test
    void jumpWhenNotAllowed() throws Exception {
        // Force the character into a state where it cannot jump
        var canJumpField = GameCharacter.class.getDeclaredField("canJump");
        canJumpField.setAccessible(true);
        canJumpField.setBoolean(gameCharacter, false);

        // Capture current state before jump
        var yVelocityField = GameCharacter.class.getDeclaredField("yVelocity");
        yVelocityField.setAccessible(true);
        int beforeYVelocity = yVelocityField.getInt(gameCharacter);

        gameCharacter.jump();

        // Verify that no state changed
        assertEquals(beforeYVelocity, yVelocityField.getInt(gameCharacter),
                "yVelocity should remain unchanged when jump is not allowed.");
        assertFalse(canJumpField.getBoolean(gameCharacter),
                "canJump should remain false when jump is not allowed.");
    }
}
