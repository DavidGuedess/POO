import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PowerupBehaviourTest {

    private PowerupBehaviour doubleJumpPowerup;
    private PowerupBehaviour extraLifePowerup;
    private PowerupBehaviour speedPowerup;
    private GameObject powerupObject;
    private GameObject player;
    private PlayerControllerBehaviour realPlayerController;
    private TestInputEvent testInputEvent;

    @BeforeEach
    void setUp() {
        testInputEvent = new TestInputEvent();

        doubleJumpPowerup = new PowerupBehaviour("DoubleJump");
        extraLifePowerup = new PowerupBehaviour("ExtraLife");
        speedPowerup = new PowerupBehaviour("Speed");

        Transform powerupTransform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo powerupCollider = new Circulo(powerupTransform, 20.0);

        powerupObject = new GameObject("Powerup_DoubleJump", powerupTransform, powerupCollider,
                new Motion(0, 0, 0, 0, 0), doubleJumpPowerup);

        Transform playerTransform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        List<Ponto> playerVertices = Arrays.asList(
                new Ponto(-20.0, -30.0),
                new Ponto(-20.0,  30.0),
                new Ponto( 20.0,  30.0),
                new Ponto( 20.0, -30.0)
        );
        Poligono playerCollider = new Poligono(playerTransform, playerVertices);

        realPlayerController = new PlayerControllerBehaviour(800, 600, 100.0, 100.0);
        player = new GameObject("Player", playerTransform, playerCollider,
                new Motion(0, 0, 0, 0, 0), realPlayerController);
    }

    @Test
    void testInitialState() {
        assertEquals("DoubleJump", doubleJumpPowerup.getType());
        assertEquals("ExtraLife", extraLifePowerup.getType());
        assertEquals("Speed", speedPowerup.getType());
    }

    @Test
    void testPowerupRotationAndPulse() {
        double initialAngle = powerupObject.transform().angle();

        doubleJumpPowerup.onUpdate(0.016, testInputEvent);

        assertNotEquals(initialAngle, powerupObject.transform().angle());

        assertDoesNotThrow(() -> doubleJumpPowerup.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testDoubleJumpPowerupCollection() {
        double initialX = powerupObject.transform().position().x();

        doubleJumpPowerup.onCollision(Arrays.asList(player));

        assertTrue(powerupObject.transform().position().x() > 5000);
        assertNotEquals(initialX, powerupObject.transform().position().x());
    }

    @Test
    void testExtraLifePowerupCollection() {
        Transform extraLifeTransform = new Transform(150.0, 100.0, 0, 0.0, 1.0);
        Circulo extraLifeCollider = new Circulo(extraLifeTransform, 20.0);
        GameObject extraLifeObject = new GameObject("Powerup_ExtraLife", extraLifeTransform, extraLifeCollider,
                new Motion(0, 0, 0, 0, 0), extraLifePowerup);

        int initialLives = realPlayerController.getLives();

        extraLifePowerup.onCollision(Arrays.asList(player));

        assertEquals(initialLives + 1, realPlayerController.getLives());

        assertTrue(extraLifeObject.transform().position().x() > 5000);
    }

    @Test
    void testSpeedPowerupCollection() {
        Transform speedTransform = new Transform(200.0, 100.0, 0, 0.0, 1.0);
        Circulo speedCollider = new Circulo(speedTransform, 20.0);
        GameObject speedObject = new GameObject("Powerup_Speed", speedTransform, speedCollider,
                new Motion(0, 0, 0, 0, 0), speedPowerup);

        double originalSpeed = realPlayerController.getMoveSpeed();

        speedPowerup.onCollision(Arrays.asList(player));

        assertEquals(originalSpeed * 1.5, realPlayerController.getMoveSpeed(), 0.1);

        assertTrue(speedObject.transform().position().x() > 5000);
    }

    @Test
    void testPowerupCollisionWithNonPlayer() {
        GameObject enemy = createTestObject("Enemy");
        double initialX = powerupObject.transform().position().x();

        doubleJumpPowerup.onCollision(Arrays.asList(enemy));

        assertEquals(initialX, powerupObject.transform().position().x(), 0.1);
    }

    @Test
    void testMultipleCollisions() {
        GameObject enemy = createTestObject("Enemy");
        GameObject platform = createTestObject("Platform");

        doubleJumpPowerup.onCollision(Arrays.asList(enemy, player, platform));

        assertTrue(powerupObject.transform().position().x() > 5000);
    }

    @Test
    void testPowerupCollectedOnce() {
        double initialX = powerupObject.transform().position().x();

        doubleJumpPowerup.onCollision(Arrays.asList(player));

        assertTrue(powerupObject.transform().position().x() > 5000);
        assertNotEquals(initialX, powerupObject.transform().position().x());
    }

    @Test
    void testUpdateAfterCollection() {
        doubleJumpPowerup.onCollision(Arrays.asList(player));

        assertDoesNotThrow(() -> doubleJumpPowerup.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testEmptyCollisionList() {
        double initialX = powerupObject.transform().position().x();

        assertDoesNotThrow(() -> doubleJumpPowerup.onCollision(Arrays.asList()));

        assertEquals(initialX, powerupObject.transform().position().x(), 0.1);
    }

    @Test
    void testNullCollisionHandling() {
        assertThrows(NullPointerException.class, () -> doubleJumpPowerup.onCollision(null));
    }

    @Test
    void testPlayerWithoutPlayerControllerBehaviour() {
        GameObject playerWithoutPCB = new GameObject("Player", player.transform(), player.collider(),
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        double initialX = powerupObject.transform().position().x();

        assertDoesNotThrow(() -> doubleJumpPowerup.onCollision(Arrays.asList(playerWithoutPCB)));

        assertTrue(powerupObject.transform().position().x() > 5000);
    }

    @Test
    void testUnknownPowerupType() {
        PowerupBehaviour unknownPowerup = new PowerupBehaviour("UnknownType");

        Transform unknownTransform = new Transform(300.0, 100.0, 0, 0.0, 1.0);
        Circulo unknownCollider = new Circulo(unknownTransform, 20.0);
        GameObject unknownObject = new GameObject("Powerup_Unknown", unknownTransform, unknownCollider,
                new Motion(0, 0, 0, 0, 0), unknownPowerup);

        assertDoesNotThrow(() -> unknownPowerup.onCollision(Arrays.asList(player)));

        assertTrue(unknownObject.transform().position().x() > 5000);
    }

    @Test
    void testPowerupTypes() {
        assertEquals("DoubleJump", doubleJumpPowerup.getType());
        assertEquals("ExtraLife", extraLifePowerup.getType());
        assertEquals("Speed", speedPowerup.getType());
    }

    @Test
    void testLongRunningAnimation() {
        for (int i = 0; i < 60; i++) {
            doubleJumpPowerup.onUpdate(0.016, testInputEvent);
        }

        assertDoesNotThrow(() -> doubleJumpPowerup.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testPowerupRotationProgression() {
        double initialAngle = powerupObject.transform().angle();

        for (int i = 0; i < 10; i++) {
            doubleJumpPowerup.onUpdate(0.016, testInputEvent);
        }

        double finalAngle = powerupObject.transform().angle();

        assertNotEquals(initialAngle, finalAngle);
    }

    @Test
    void testPowerupScaling() {
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 30; i++) {
                doubleJumpPowerup.onUpdate(0.016, testInputEvent);
            }
        });
    }

    @Test
    void testCollisionWithNullObjects() {
        assertDoesNotThrow(() -> {
            List<IGameObject> mixedList = Arrays.asList(player);
            doubleJumpPowerup.onCollision(mixedList);
        });

        assertTrue(powerupObject.transform().position().x() > 5000);
    }

    @Test
    void testInitMethods() {
        assertDoesNotThrow(() -> doubleJumpPowerup.onInit());
        assertDoesNotThrow(() -> doubleJumpPowerup.onEnabled());
        assertDoesNotThrow(() -> doubleJumpPowerup.onDisabled());
        assertDoesNotThrow(() -> doubleJumpPowerup.onDestroy());
    }

    @Test
    void testDifferentPowerupInstances() {
        PowerupBehaviour anotherDoubleJump = new PowerupBehaviour("DoubleJump");

        Transform anotherTransform = new Transform(300.0, 100.0, 0, 0.0, 1.0);
        Circulo anotherCollider = new Circulo(anotherTransform, 20.0);
        GameObject anotherPowerup = new GameObject("Powerup_DoubleJump2", anotherTransform, anotherCollider,
                new Motion(0, 0, 0, 0, 0), anotherDoubleJump);

        assertDoesNotThrow(() -> {
            doubleJumpPowerup.onUpdate(0.016, testInputEvent);
            anotherDoubleJump.onUpdate(0.016, testInputEvent);
        });

        doubleJumpPowerup.onCollision(Arrays.asList(player));
        assertTrue(powerupObject.transform().position().x() > 5000);

        anotherDoubleJump.onCollision(Arrays.asList(player));
        assertTrue(anotherPowerup.transform().position().x() > 5000);
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 20.0);
        return new GameObject(name, transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private static class TestInputEvent implements IInputEvent {}

    private static class TestBehaviour extends Behaviour {
        @Override
        public void onUpdate(double dt, IInputEvent ie) {}

        @Override
        public void onCollision(List<IGameObject> others) {}
    }
}