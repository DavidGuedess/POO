import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShootingEnemyBehaviourTest {

    private ShootingEnemyBehaviour shootingEnemyBehaviour;
    private GameObject enemy;
    private GameObject player;
    private GameEngine gameEngine;
    private TestInputEvent testInputEvent;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(800, 600);
        testInputEvent = new TestInputEvent();

        shootingEnemyBehaviour = new ShootingEnemyBehaviour(100.0, 300.0, 150.0, gameEngine);

        Transform enemyTransform = new Transform(250.0, 100.0, 0, 0.0, 1.0);
        List<Ponto> enemyVertices = Arrays.asList(
                new Ponto(-20.0, -30.0),
                new Ponto(-20.0,  30.0),
                new Ponto( 20.0,  30.0),
                new Ponto( 20.0, -30.0)
        );
        Poligono enemyCollider = new Poligono(enemyTransform, enemyVertices);

        enemy = new GameObject("ShootingEnemy", enemyTransform, enemyCollider,
                new Motion(0, 0, 0, 0, 0), shootingEnemyBehaviour);

        gameEngine.addEnabled(enemy);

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

        gameEngine.addEnabled(player);
    }

    @Test
    void testInitialState() {
        assertEquals(150.0, shootingEnemyBehaviour.getShootRange());
        assertEquals(3.0, shootingEnemyBehaviour.getShootInterval());
        assertFalse(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testPatrolMovement() {
        gameEngine.destroyAll();

        shootingEnemyBehaviour.onInit();

        Motion motion = enemy.getMotion();

        shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertEquals(60.0, motion.vx, 0.1);
    }

    @Test
    void testPlayerDetectionAndShooting() {
        gameEngine.addEnabled(player);

        shootingEnemyBehaviour.onInit();

        for (int i = 0; i < 200; i++) {
            shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        assertTrue(gameEngine.getEnabled().size() > 1);
    }

    @Test
    void testPlayerOutOfRange() {
        player.transform().move(new Ponto(200, 0), 0);


        for (int i = 0; i < 200; i++) {
            shootingEnemyBehaviour.onUpdate(0.016, null);
        }

        assertEquals(2, gameEngine.getEnabled().size());
        assertFalse(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testPlayerInRange() {
        gameEngine.addEnabled(player);

        shootingEnemyBehaviour.onInit();
        shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertTrue(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testPatrolBoundaries() {
        gameEngine.destroyAll();

        shootingEnemyBehaviour.onInit();

        enemy.transform().move(new Ponto(150, 0), 0);

        shootingEnemyBehaviour.onUpdate(0.016, null);

        shootingEnemyBehaviour.onUpdate(0.016, null);

        Motion motion = enemy.getMotion();

        assertEquals(-60.0, motion.vx, 0.1);
    }

    @Test
    void testPatrolLeftBoundary() {

        gameEngine.destroyAll();

        shootingEnemyBehaviour.onInit();

        enemy.transform().move(new Ponto(-150, 0), 0);

        for (int i = 0; i < 10; i++) {
            shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        Motion motion = enemy.getMotion();

        assertTrue(motion.vx > 0);
    }

    @Test
    void testPlayerCollision() {
        shootingEnemyBehaviour.onCollision(Arrays.asList(player));

        assertDoesNotThrow(() -> shootingEnemyBehaviour.onCollision(Arrays.asList(player)));
    }

    @Test
    void testShootingIntervalReset() {
        gameEngine.addEnabled(player);

        shootingEnemyBehaviour.onInit();

        int initialProjectileCount = gameEngine.getEnabled().size();

        for (int i = 0; i < 200; i++) {
            shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        int afterFirstShot = gameEngine.getEnabled().size();
        assertTrue(afterFirstShot > initialProjectileCount);

        for (int i = 0; i < 200; i++) {
            shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        int afterSecondShot = gameEngine.getEnabled().size();
        assertTrue(afterSecondShot > afterFirstShot);
    }

    @Test
    void testNullGameEngineHandling() {
        ShootingEnemyBehaviour nullEngineBehaviour = new ShootingEnemyBehaviour(100.0, 400.0, 150.0, null);

        assertDoesNotThrow(() -> nullEngineBehaviour.onInit());
        assertDoesNotThrow(() -> nullEngineBehaviour.onUpdate(0.016, testInputEvent));
        assertFalse(nullEngineBehaviour.isPlayerInRange());
    }

    @Test
    void testPlayerSearchWithMultipleObjects() {
        GameObject enemy2 = createTestObject("Enemy");
        GameObject coin = createTestObject("Coin");

        gameEngine.addEnabled(enemy2);
        gameEngine.addEnabled(player);
        gameEngine.addEnabled(coin);

        shootingEnemyBehaviour.onInit();
        shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertTrue(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testPlayerWithLowercaseName() {
        GameObject playerLowercase = createTestObject("player");

        gameEngine.addEnabled(playerLowercase);

        shootingEnemyBehaviour.onInit();
        shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertTrue(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testEmptyEnabledObjectsList() {
        gameEngine.destroyAll();

        shootingEnemyBehaviour.onInit();
        shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertFalse(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testCollisionWithMultipleObjects() {
        GameObject platform = createTestObject("Platform");
        GameObject coin = createTestObject("Coin");

        assertDoesNotThrow(() -> shootingEnemyBehaviour.onCollision(Arrays.asList(platform, player, coin)));
    }

    @Test
    void testCollisionWithNullObjects() {
        List<IGameObject> collisionList = Arrays.asList(player, null);

        assertDoesNotThrow(() -> shootingEnemyBehaviour.onCollision(collisionList));
    }

    @Test
    void testCollisionWithNullList() {
        assertDoesNotThrow(() -> shootingEnemyBehaviour.onCollision(null));
    }

    @Test
    void testObjectWithNullName() {
        GameObject nullNameObject = new GameObject(null, createTestTransform(), createTestCollider(),
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        gameEngine.addEnabled(nullNameObject);

        assertDoesNotThrow(() -> shootingEnemyBehaviour.onInit());
        assertDoesNotThrow(() -> shootingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testPlayerPositionAtSameLocation() {
        player.transform().move(new Ponto(-50, 0), 0);

        gameEngine.addEnabled(player);

        shootingEnemyBehaviour.onInit();

        assertDoesNotThrow(() -> shootingEnemyBehaviour.onUpdate(0.016, testInputEvent));
        assertTrue(shootingEnemyBehaviour.isPlayerInRange());
    }

    @Test
    void testOnDestroy() {
        assertDoesNotThrow(() -> shootingEnemyBehaviour.onDestroy());
    }

    @Test
    void testProjectileCreationProperties() {
        gameEngine.addEnabled(player);
        shootingEnemyBehaviour.onInit();

        int initialCount = gameEngine.getEnabled().size();

        for (int i = 0; i < 200; i++) {
            shootingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        assertTrue(gameEngine.getEnabled().size() > initialCount);

        boolean foundProjectile = false;
        for (IGameObject obj : gameEngine.getEnabled()) {
            if (obj.name().startsWith("EnemyProjectile")) {
                foundProjectile = true;
                break;
            }
        }
        assertTrue(foundProjectile);
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(200.0, 100.0, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 20.0);
        return new GameObject(name, transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private Transform createTestTransform() {
        return new Transform(200.0, 100.0, 0, 0.0, 1.0);
    }

    private Circulo createTestCollider() {
        return new Circulo(createTestTransform(), 20.0);
    }

    private static class TestInputEvent implements IInputEvent {}

    private static class TestBehaviour extends Behaviour {
        @Override
        public void onUpdate(double dt, IInputEvent ie) {}

        @Override
        public void onCollision(List<IGameObject> others){}
    }
}