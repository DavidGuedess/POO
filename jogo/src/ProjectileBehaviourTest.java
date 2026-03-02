import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectileBehaviourTest {

    private ProjectileBehaviour projectileBehaviour;
    private GameObject projectile;
    private GameObject player;
    private GameObject platform;
    private GameEngine gameEngine;
    private TestInputEvent testInputEvent;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(800, 600);
        testInputEvent = new TestInputEvent();

        projectileBehaviour = new ProjectileBehaviour(2.0, gameEngine);

        Transform projectileTransform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo projectileCollider = new Circulo(projectileTransform, 5.0);

        projectile = new GameObject("EnemyProjectile", projectileTransform, projectileCollider,
                new Motion(200.0, 0, 0, 0, 0), projectileBehaviour);

        Transform playerTransform = new Transform(200.0, 100.0, 0, 0.0, 1.0);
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

        gameEngine.addEnabled(projectile);
    }

    @Test
    void testInitialState() {
        assertEquals(2.0, projectileBehaviour.getLifetime());
        assertEquals(0.0, projectileBehaviour.getTimeAlive(), 0.001);
        assertFalse(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testProjectileMovement() {
        double initialX = projectile.transform().position().x();

        projectileBehaviour.onUpdate(0.016, testInputEvent);

        double newX = projectile.transform().position().x();

        assertTrue(newX > initialX);
        assertEquals(initialX + 3.2, newX, 0.1);
    }

    @Test
    void testLifetimeExpiration() {
        for (int i = 0; i < 130; i++) {
            projectileBehaviour.onUpdate(0.016, testInputEvent);
        }

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testCollisionWithPlayer() {
        projectileBehaviour.onCollision(Arrays.asList(player));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testCollisionWithPlatform() {
        projectileBehaviour.onCollision(Arrays.asList(platform));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testCollisionWithMovingPlatform() {
        GameObject movingPlatform = createTestObject("MovingPlatform");

        projectileBehaviour.onCollision(Arrays.asList(movingPlatform));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testCollisionWithNonDestructiveObject() {
        GameObject enemy = createTestObject("Enemy");

        projectileBehaviour.onCollision(Arrays.asList(enemy));

        assertFalse(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testMultipleCollisions() {
        GameObject enemy = createTestObject("Enemy");

        projectileBehaviour.onCollision(Arrays.asList(enemy, player, platform));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }


    @Test
    void testRightBoundDestruction() {
        projectile.transform().move(new Ponto(950, 0), 0);

        projectileBehaviour.onUpdate(0.016, testInputEvent);

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testVerticalBoundsDestruction() {
        projectile.transform().move(new Ponto(0, -250), 0);

        projectileBehaviour.onUpdate(0.016, testInputEvent);

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testUpdateAfterDestruction() {
        projectileBehaviour.onCollision(Arrays.asList(player));
        assertTrue(projectileBehaviour.isMarkedForDestruction());

        assertDoesNotThrow(() -> projectileBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testCollisionAfterDestruction() {
        projectileBehaviour.onCollision(Arrays.asList(player));
        assertTrue(projectileBehaviour.isMarkedForDestruction());

        projectileBehaviour.onCollision(Arrays.asList(platform));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testNullGameEngine() {
        ProjectileBehaviour nullEngineBehaviour = new ProjectileBehaviour(1.0, null);

        Transform transform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 5.0);
        GameObject testProjectile = new GameObject("TestProjectile", transform, collider,
                new Motion(100.0, 0, 0, 0, 0), nullEngineBehaviour);

        assertDoesNotThrow(() -> nullEngineBehaviour.onUpdate(0.016, testInputEvent));
        assertDoesNotThrow(() -> nullEngineBehaviour.onCollision(Arrays.asList(player)));
    }

    @Test
    void testNullCollisionList() {
        assertDoesNotThrow(() -> projectileBehaviour.onCollision(null));

        assertFalse(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testEmptyCollisionList() {
        projectileBehaviour.onCollision(Arrays.asList());

        assertFalse(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testCollisionWithNullObject() {
        List<IGameObject> collisionList = Arrays.asList(player, null, platform);

        assertDoesNotThrow(() -> projectileBehaviour.onCollision(collisionList));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testCollisionWithObjectWithNullName() {
        GameObject nullNameObject = new GameObject(null, createTestTransform(), createTestCollider(),
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        projectileBehaviour.onCollision(Arrays.asList(nullNameObject));

        assertFalse(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testTimeAliveProgression() {
        assertEquals(0.0, projectileBehaviour.getTimeAlive(), 0.001);

        projectileBehaviour.onUpdate(0.5, testInputEvent);
        assertEquals(0.5, projectileBehaviour.getTimeAlive(), 0.001);

        projectileBehaviour.onUpdate(0.3, testInputEvent);
        assertEquals(0.8, projectileBehaviour.getTimeAlive(), 0.001);
    }

    @Test
    void testPlayerCollisionCaseInsensitive() {
        GameObject playerLowercase = createTestObject("player");

        projectileBehaviour.onCollision(Arrays.asList(playerLowercase));

        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testOnDestroy() {
        assertDoesNotThrow(() -> projectileBehaviour.onDestroy());
        assertTrue(projectileBehaviour.isMarkedForDestruction());
    }

    @Test
    void testNullTransformHandling() {
        ProjectileBehaviour corruptedBehaviour = new ProjectileBehaviour(1.0, gameEngine);

        Transform nullTransform = null;
        try {
            GameObject corruptedProjectile = new GameObject("Corrupted", nullTransform, createTestCollider(),
                    new Motion(0, 0, 0, 0, 0), corruptedBehaviour);
        } catch (Exception e) {
        }

        assertDoesNotThrow(() -> corruptedBehaviour.onUpdate(0.016, testInputEvent));
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 20.0);
        return new GameObject(name, transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private Transform createTestTransform() {
        return new Transform(100.0, 100.0, 0, 0.0, 1.0);
    }

    private Circulo createTestCollider() {
        return new Circulo(createTestTransform(), 10.0);
    }

    private static class TestInputEvent implements IInputEvent {}

    private static class TestBehaviour extends Behaviour {
        @Override
        public void onUpdate(double dt, IInputEvent ie) {}

        @Override
        public void onCollision(List<IGameObject> others) {}
    }
}