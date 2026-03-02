import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.event.KeyEvent;
import java.awt.Component;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerControllerBehaviourTest {

    private PlayerControllerBehaviour playerController;
    private GameObject player;
    private GameObject platform;
    private GameObject enemy;
    private GameObject coin;
    private Component testComponent;

    @BeforeEach
    void setUp() {
        testComponent = new Component() {};

        double spawnX = 100.0, spawnY = 100.0;
        Transform playerTransform = new Transform(spawnX, spawnY, 0, 0.0, 1.0);
        List<Ponto> playerVertices = Arrays.asList(
                new Ponto(-20.0, -30.0),
                new Ponto(-20.0,  30.0),
                new Ponto( 20.0,  30.0),
                new Ponto( 20.0, -30.0)
        );
        Poligono playerCollider = new Poligono(playerTransform, playerVertices);

        playerController = new PlayerControllerBehaviour(800, 600, spawnX, spawnY);

        player = new GameObject("Player", playerTransform, playerCollider,
                new Motion(0, 0, 0, 0, 0), playerController);

        Transform platformTransform = new Transform(100.0, 150.0, 0, 0.0, 1.0);
        List<Ponto> platformVertices = Arrays.asList(
                new Ponto(-50.0, -10.0),
                new Ponto(-50.0,  10.0),
                new Ponto( 50.0,  10.0),
                new Ponto( 50.0, -10.0)
        );
        Poligono platformCollider = new Poligono(platformTransform, platformVertices);
        platform = new GameObject("Platform", platformTransform, platformCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        Transform enemyTransform = new Transform(200.0, 100.0, 0, 0.0, 1.0);
        Circulo enemyCollider = new Circulo(enemyTransform, 20.0);
        enemy = new GameObject("Enemy", enemyTransform, enemyCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        Transform coinTransform = new Transform(150.0, 100.0, 0, 0.0, 1.0);
        Circulo coinCollider = new Circulo(coinTransform, 15.0);
        coin = new GameObject("Coin", coinTransform, coinCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    @Test
    void testInitialState() {
        assertEquals(3, playerController.getLives());
        assertEquals(0, playerController.getCoins());
        assertFalse(playerController.isFacingLeft());
        assertFalse(playerController.isLevelComplete());
        assertEquals(200.0, playerController.getMoveSpeed());
    }

    @Test
    void testMovementInput() {
        KeyEvent rightKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, 'D');
        KeyEventWrapper rightPressed = new KeyEventWrapper(rightKeyEvent);

        playerController.onUpdate(0.016, rightPressed);
        assertFalse(playerController.isFacingLeft());

        KeyEvent rightReleaseEvent = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, 'D');
        KeyEventWrapper rightReleased = new KeyEventWrapper(rightReleaseEvent);

        playerController.onUpdate(0.016, rightReleased);

        KeyEvent leftKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, 'A');
        KeyEventWrapper leftPressed = new KeyEventWrapper(leftKeyEvent);

        playerController.onUpdate(0.016, leftPressed);
        assertTrue(playerController.isFacingLeft());
    }

    @Test
    void testAlternativeMovementKeys() {
        KeyEvent dKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_D, 'D');
        KeyEventWrapper dPressed = new KeyEventWrapper(dKeyEvent);

        playerController.onUpdate(0.016, dPressed);
        assertFalse(playerController.isFacingLeft());

        KeyEvent dReleaseEvent = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_D, 'D');
        KeyEventWrapper dReleased = new KeyEventWrapper(dReleaseEvent);

        playerController.onUpdate(0.016, dReleased);

        KeyEvent aKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_A, 'A');
        KeyEventWrapper aPressed = new KeyEventWrapper(aKeyEvent);

        playerController.onUpdate(0.016, aPressed);
        assertTrue(playerController.isFacingLeft());
    }

    @Test
    void testJumpInput() {
        KeyEvent jumpKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');
        KeyEventWrapper jumpPressed = new KeyEventWrapper(jumpKeyEvent);

        playerController.onCollision(Arrays.asList(platform));

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, jumpPressed));
    }

    @Test
    void testPlatformCollision() {

        player.transform().move(new Ponto(0, -50), 0);

        playerController.onCollision(Arrays.asList(platform));

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, null));
    }

    @Test
    void testEnemyCollisionFromAbove() {
        player.transform().move(new Ponto(100, -50), 0);

        assertDoesNotThrow(() -> playerController.onCollision(Arrays.asList(enemy)));
    }

    @Test
    void testCoinCollection() {
        int initialCoins = playerController.getCoins();

        playerController.onCollision(Arrays.asList(coin));

        assertEquals(initialCoins + 1, playerController.getCoins());
    }

    @Test
    void testCheckpointActivation() {
        GameObject checkpoint = createCheckpoint(200.0, 100.0);

        assertDoesNotThrow(() -> playerController.onCollision(Arrays.asList(checkpoint)));
    }

    @Test
    void testPowerupCollection() {
        GameObject doubleJumpPowerup = createPowerup("Powerup_DoubleJump", 150.0, 100.0);

        assertDoesNotThrow(() -> playerController.onCollision(Arrays.asList(doubleJumpPowerup)));
    }

    @Test
    void testVictoryPlatformCollision() {
        GameObject victoryPlatform = createVictoryPlatform(300.0, 100.0);

        playerController.onCollision(Arrays.asList(victoryPlatform));

        assertTrue(playerController.isLevelComplete());
    }

    @Test
    void testDoubleJumpEnabled() {
        playerController.setDoubleJumpEnabled(true);

        KeyEvent jumpKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');
        KeyEventWrapper jumpPressed = new KeyEventWrapper(jumpKeyEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, jumpPressed));
    }

    @Test
    void testAddLife() {
        int initialLives = playerController.getLives();

        playerController.addLife();

        assertEquals(initialLives + 1, playerController.getLives());
    }

    @Test
    void testMoveSpeedChange() {
        double newSpeed = 300.0;

        playerController.setMoveSpeed(newSpeed);

        assertEquals(newSpeed, playerController.getMoveSpeed());
    }

    @Test
    void testFacingDirection() {
        assertFalse(playerController.isFacingLeft());

        KeyEvent leftKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, 'A');
        KeyEventWrapper leftPressed = new KeyEventWrapper(leftKeyEvent);

        playerController.onUpdate(0.016, leftPressed);

        assertTrue(playerController.isFacingLeft());

        KeyEvent leftReleaseEvent = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, 'A');
        KeyEventWrapper leftReleased = new KeyEventWrapper(leftReleaseEvent);

        playerController.onUpdate(0.016, leftReleased);

        KeyEvent rightKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, 'D');
        KeyEventWrapper rightPressed = new KeyEventWrapper(rightKeyEvent);

        playerController.onUpdate(0.016, rightPressed);

        assertFalse(playerController.isFacingLeft());
    }

    @Test
    void testGravityApplication() {
        assertDoesNotThrow(() -> playerController.onUpdate(0.016, null));
    }

    @Test
    void testMultipleCollisionHandling() {
        List<IGameObject> multipleObjects = Arrays.asList(platform, coin, enemy);

        assertDoesNotThrow(() -> playerController.onCollision(multipleObjects));
    }

    @Test
    void testKeyReleaseHandling() {
        KeyEvent jumpReleaseEvent = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');
        KeyEventWrapper jumpReleased = new KeyEventWrapper(jumpReleaseEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, jumpReleased));
    }

    @Test
    void testRidingPlatformState() {
        playerController.setRidingPlatform(true);
        playerController.setRidingPlatformVelocity(new Ponto(50, 0));

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, null));
    }

    @Test
    void testEmptyCollisionList() {
        assertDoesNotThrow(() -> playerController.onCollision(Arrays.asList()));
    }

    @Test
    void testNullInputHandling() {
        assertDoesNotThrow(() -> playerController.onUpdate(0.016, null));
    }

    @Test
    void testDifferentKeyInputs() {
        KeyEvent aKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_A, 'A');
        KeyEventWrapper aPressed = new KeyEventWrapper(aKeyEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, aPressed));

        KeyEvent aReleaseEvent = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_A, 'A');
        KeyEventWrapper aReleased = new KeyEventWrapper(aReleaseEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, aReleased));

        KeyEvent dKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_D, 'D');
        KeyEventWrapper dPressed = new KeyEventWrapper(dKeyEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, dPressed));

        KeyEvent dReleaseEvent = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_D, 'D');
        KeyEventWrapper dReleased = new KeyEventWrapper(dReleaseEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, dReleased));

        KeyEvent wKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_W, 'W');
        KeyEventWrapper wPressed = new KeyEventWrapper(wKeyEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, wPressed));
    }

    @Test
    void testFastFallInput() {
        KeyEvent downKeyEvent = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_DOWN, 'S');
        KeyEventWrapper downPressed = new KeyEventWrapper(downKeyEvent);

        assertDoesNotThrow(() -> playerController.onUpdate(0.016, downPressed));
    }

    @Test
    void testSequentialKeyPresses() {

        KeyEvent rightPress = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, 'D');
        playerController.onUpdate(0.016, new KeyEventWrapper(rightPress));
        assertFalse(playerController.isFacingLeft());

        KeyEvent rightRelease = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, 'D');
        playerController.onUpdate(0.016, new KeyEventWrapper(rightRelease));

        KeyEvent leftPress = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, 'A');
        playerController.onUpdate(0.016, new KeyEventWrapper(leftPress));
        assertTrue(playerController.isFacingLeft());
    }

    @Test
    void testJumpWithDifferentKeys() {
        KeyEvent spacePress = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');
        assertDoesNotThrow(() -> playerController.onUpdate(0.016, new KeyEventWrapper(spacePress)));

        KeyEvent spaceRelease = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' ');
        playerController.onUpdate(0.016, new KeyEventWrapper(spaceRelease));

        KeyEvent wPress = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_W, 'W');
        assertDoesNotThrow(() -> playerController.onUpdate(0.016, new KeyEventWrapper(wPress)));

        KeyEvent wRelease = new KeyEvent(testComponent, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, KeyEvent.VK_W, 'W');
        playerController.onUpdate(0.016, new KeyEventWrapper(wRelease));

        KeyEvent upPress = new KeyEvent(testComponent, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, KeyEvent.VK_UP, KeyEvent.CHAR_UNDEFINED);
        assertDoesNotThrow(() -> playerController.onUpdate(0.016, new KeyEventWrapper(upPress)));
    }

    private GameObject createCheckpoint(double x, double y) {
        Transform transform = new Transform(x, y, 0, 0.0, 1.0);
        List<Ponto> vertices = Arrays.asList(
                new Ponto(-15.0, -30.0),
                new Ponto(-15.0,  30.0),
                new Ponto( 15.0,  30.0),
                new Ponto( 15.0, -30.0)
        );
        Poligono collider = new Poligono(transform, vertices);
        return new GameObject("Checkpoint", transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private GameObject createPowerup(String name, double x, double y) {
        Transform transform = new Transform(x, y, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 20.0);
        return new GameObject(name, transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private GameObject createVictoryPlatform(double x, double y) {
        Transform transform = new Transform(x, y, 0, 0.0, 1.0);
        List<Ponto> vertices = Arrays.asList(
                new Ponto(-25.0, -10.0),
                new Ponto(-25.0,  10.0),
                new Ponto( 25.0,  10.0),
                new Ponto( 25.0, -10.0)
        );
        Poligono collider = new Poligono(transform, vertices);
        return new GameObject("VictoryPlatform", transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private static class TestBehaviour extends Behaviour {
        @Override
        public void onUpdate(double dt, IInputEvent ie) {}

        @Override
        public void onCollision(List<IGameObject> others) {}
    }
}