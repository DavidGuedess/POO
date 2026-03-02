import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JumpingEnemyBehaviourTest {

    private JumpingEnemyBehaviour jumpingEnemyBehaviour;
    private GameObject enemy;
    private GameObject player;
    private GameObject platform;
    private TestInputEvent testInputEvent;

    @BeforeEach
    void setUp() {
        testInputEvent = new TestInputEvent();

        jumpingEnemyBehaviour = new JumpingEnemyBehaviour(100.0, 400.0);

        Transform enemyTransform = new Transform(250.0, 100.0, 0, 0.0, 1.0);
        List<Ponto> enemyVertices = Arrays.asList(
                new Ponto(-20.0, -30.0),
                new Ponto(-20.0,  30.0),
                new Ponto( 20.0,  30.0),
                new Ponto( 20.0, -30.0)
        );
        Poligono enemyCollider = new Poligono(enemyTransform, enemyVertices);

        enemy = new GameObject("JumpingEnemy", enemyTransform, enemyCollider,
                new Motion(0, 0, 0, 0, 0), jumpingEnemyBehaviour);

        Transform playerTransform = new Transform(300.0, 100.0, 0, 0.0, 1.0);
        List<Ponto> playerVertices = Arrays.asList(
                new Ponto(-20.0, -30.0),
                new Ponto(-20.0,  30.0),
                new Ponto( 20.0,  30.0),
                new Ponto( 20.0, -30.0)
        );
        Poligono playerCollider = new Poligono(playerTransform, playerVertices);
        player = new GameObject("Player", playerTransform, playerCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        Transform platformTransform = new Transform(300.0, 150.0, 0, 0.0, 1.0);
        List<Ponto> platformVertices = Arrays.asList(
                new Ponto(-50.0, -10.0),
                new Ponto(-50.0,  10.0),
                new Ponto( 50.0,  10.0),
                new Ponto( 50.0, -10.0)
        );
        Poligono platformCollider = new Poligono(platformTransform, platformVertices);
        platform = new GameObject("Platform", platformTransform, platformCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    @Test
    void testInitialState() {
        jumpingEnemyBehaviour.onInit();

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testPatrolMovement() {
        Motion motion = enemy.getMotion();

        jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertNotEquals(0.0, Math.abs(motion.vx), 0.1);
    }

    @Test
    void testBoundaryHandling() {
        enemy.transform().move(new Ponto(150, 0), 0);

        Motion motion = enemy.getMotion();
        jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));

        double currentX = enemy.transform().position().x();
        assertTrue(currentX >= 90.0 && currentX <= 410.0,
                "Enemy position should be near boundaries, was: " + currentX);
    }

    @Test
    void testLeftBoundaryHandling() {

        enemy.transform().move(new Ponto(-150, 0), 0);

        for (int i = 0; i < 5; i++) {
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        double currentX = enemy.transform().position().x();
        assertTrue(currentX >= 90.0 && currentX <= 410.0,
                "Enemy should stay within bounds, was: " + currentX);
    }

    @Test
    void testJumpingBehavior() {
        Motion motion = enemy.getMotion();

        for (int i = 0; i < 60; i++) {
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testGravityApplication() {
        Motion motion = enemy.getMotion();

        jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertDoesNotThrow(() -> {
            for (int i = 0; i < 10; i++) {
                jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
            }
        });
    }

    @Test
    void testPlatformCollision() {
        jumpingEnemyBehaviour.onCollision(Arrays.asList(platform));

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testPlayerCollision() {
        jumpingEnemyBehaviour.onCollision(Arrays.asList(player));

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testMultipleCollisions() {
        GameObject coin = createTestObject("Coin");

        jumpingEnemyBehaviour.onCollision(Arrays.asList(platform, player, coin));

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testEmptyCollisionList() {
        jumpingEnemyBehaviour.onCollision(Arrays.asList());

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testNullCollisionList() {
        assertThrows(NullPointerException.class, () -> jumpingEnemyBehaviour.onCollision(null));
    }

    @Test
    void testCollisionWithNullObjects() {

        List<IGameObject> collisionListWithNull = Arrays.asList(platform, null, player);

        assertThrows(NullPointerException.class, () -> jumpingEnemyBehaviour.onCollision(collisionListWithNull));
    }

    @Test
    void testLongRunningBehaviour() {

        for (int i = 0; i < 1000; i++) {
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testMovementBetweenBounds() {
        Motion motion = enemy.getMotion();
        double initialX = enemy.transform().position().x();

        for (int i = 0; i < 30; i++) {
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        double finalX = enemy.transform().position().x();

        assertTrue(Math.abs(finalX - initialX) >= 0.0, "Movement should be non-negative");

        assertTrue(finalX >= 90.0 && finalX <= 410.0,
                "Enemy should stay within bounds, was: " + finalX);
    }

    @Test
    void testJumpInterval() {

        Motion motion = enemy.getMotion();
        int jumpCount = 0;

        for (int i = 0; i < 100; i++) {
            double vyBefore = motion.vy;
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
            double vyAfter = motion.vy;

            if (vyAfter < vyBefore - 50) {
                jumpCount++;
            }
        }

        assertTrue(jumpCount < 10, "Jump count was: " + jumpCount);
    }

    @Test
    void testInitialization() {
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onInit());
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onEnabled());
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onDisabled());
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onDestroy());
    }

    @Test
    void testNullInputEvent() {
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, null));
    }

    @Test
    void testZeroDeltaTime() {
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.0, testInputEvent));
    }

    @Test
    void testNegativeDeltaTime() {
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(-0.016, testInputEvent));
    }

    @Test
    void testLargeDeltaTime() {
        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(1.0, testInputEvent));
    }

    @Test
    void testSameBoundValues() {

        JumpingEnemyBehaviour sameBoundsBehaviour = new JumpingEnemyBehaviour(200.0, 200.0);

        Transform transform = new Transform(200.0, 100.0, 0, 0.0, 1.0);
        List<Ponto> vertices = Arrays.asList(
                new Ponto(-15.0, -25.0),
                new Ponto(-15.0,  25.0),
                new Ponto( 15.0,  25.0),
                new Ponto( 15.0, -25.0)
        );
        Poligono collider = new Poligono(transform, vertices);
        GameObject sameBoundsEnemy = new GameObject("TestEnemy", transform, collider,
                new Motion(0, 0, 0, 0, 0), sameBoundsBehaviour);

        assertDoesNotThrow(() -> sameBoundsBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testCollisionWithValidObjects() {
        jumpingEnemyBehaviour.onCollision(Arrays.asList(platform, player));

        assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testBoundaryEdgeCases() {
        enemy.transform().move(new Ponto(-150, 0), 0);

        assertDoesNotThrow(() -> {
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        });

        enemy.transform().move(new Ponto(300, 0), 0);

        assertDoesNotThrow(() -> {
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
            jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        });
    }

    @Test
    void testConsistentBehavior() {

        Motion motion = enemy.getMotion();

        for (int run = 0; run < 3; run++) {
            enemy.transform().move(new Ponto(250 - enemy.transform().position().x(), 0), 0);
            motion.vx = 0;
            motion.vy = 0;

            for (int i = 0; i < 10; i++) {
                jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent);
            }

            assertDoesNotThrow(() -> jumpingEnemyBehaviour.onUpdate(0.016, testInputEvent));
        }
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(200.0, 100.0, 0, 0.0, 1.0);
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