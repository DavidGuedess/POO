import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ChasingEnemyBehaviourTest {

    private ChasingEnemyBehaviour chasingEnemyBehaviour;
    private GameObject enemy;
    private GameObject player;
    private GameEngine gameEngine;
    private TestInputEvent testInputEvent;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(800, 600);
        testInputEvent = new TestInputEvent();

        Transform enemyTransform = new Transform(300.0, 400.0, 0, 0.0, 1.0);
        List<Ponto> enemyVertices = Arrays.asList(
                new Ponto(-20.0, -30.0),
                new Ponto(-20.0,  30.0),
                new Ponto( 20.0,  30.0),
                new Ponto( 20.0, -30.0)
        );
        Poligono enemyCollider = new Poligono(enemyTransform, enemyVertices);

        chasingEnemyBehaviour = new ChasingEnemyBehaviour(200.0, 500.0, 100.0);
        chasingEnemyBehaviour.setGameEngine(gameEngine);

        enemy = new GameObject("ChasingEnemy", enemyTransform, enemyCollider,
                new Motion(0, 0, 0, 0, 0), chasingEnemyBehaviour);

        Transform playerTransform = new Transform(350.0, 400.0, 0, 0.0, 1.0);
        List<Ponto> playerVertices = Arrays.asList(
                new Ponto(-15.0, -25.0),
                new Ponto(-15.0,  25.0),
                new Ponto( 15.0,  25.0),
                new Ponto( 15.0, -25.0)
        );
        Poligono playerCollider = new Poligono(playerTransform, playerVertices);
        player = new GameObject("Player", playerTransform, playerCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    @Test
    void testInitialState() {
        assertFalse(chasingEnemyBehaviour.isChasingPlayer());
        assertEquals(100.0, chasingEnemyBehaviour.getDetectionRange());
    }

    @Test
    void testPatrolBehaviorWithoutPlayer() {
        gameEngine.destroyAll();

        chasingEnemyBehaviour.onInit();

        Motion motion = enemy.getMotion();

        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertEquals(75.0, motion.vx, 0.1);
        assertFalse(chasingEnemyBehaviour.isChasingPlayer());
    }

    @Test
    void testChasingBehaviorWhenPlayerInRange() {
        gameEngine.addEnabled(player);

        chasingEnemyBehaviour.onInit();
        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        Motion motion = enemy.getMotion();

        assertEquals(150.0, motion.vx, 0.1);
        assertTrue(chasingEnemyBehaviour.isChasingPlayer());
    }

    @Test
    void testChasingBehaviorWhenPlayerToTheLeft() {
        player.transform().move(new Ponto(-100.0, 0), 0);

        gameEngine.addEnabled(player);

        chasingEnemyBehaviour.onInit();
        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        Motion motion = enemy.getMotion();

        assertEquals(-150.0, motion.vx, 0.1);
        assertTrue(chasingEnemyBehaviour.isChasingPlayer());
    }

    @Test
    void testPatrolBehaviorWhenPlayerOutOfRange() {
        player.transform().move(new Ponto(200.0, 0), 0);

        gameEngine.addEnabled(player);

        chasingEnemyBehaviour.onInit();
        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        Motion motion = enemy.getMotion();

        assertEquals(75.0, motion.vx, 0.1);
        assertFalse(chasingEnemyBehaviour.isChasingPlayer());
    }

    @Test
    void testPatrolBoundaryHandling() {

        gameEngine.destroyAll();

        chasingEnemyBehaviour.onInit();


        enemy.transform().move(new Ponto(200.0, 0), 0);

        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        Motion motion = enemy.getMotion();

        assertEquals(-75.0, motion.vx, 0.1);
    }

    @Test
    void testPatrolLeftBoundaryHandling() {
        gameEngine.destroyAll();

        chasingEnemyBehaviour.onInit();

        enemy.transform().move(new Ponto(-100.0, 0), 0);

        for (int i = 0; i < 10; i++) {
            chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);
        }

        Motion motion = enemy.getMotion();

        assertTrue(motion.vx > 0);
    }

    @Test
    void testPlayerCollisionDetection() {
        chasingEnemyBehaviour.onCollision(Arrays.asList(player));

        assertDoesNotThrow(() -> chasingEnemyBehaviour.onCollision(Arrays.asList(player)));
    }

    @Test
    void testPlayerSearchWithMultipleObjects() {
        GameObject otherObject = createTestObject("Enemy");
        GameObject playerObject = createTestObject("Player");

        gameEngine.addEnabled(otherObject);
        gameEngine.addEnabled(playerObject);

        chasingEnemyBehaviour.onInit();

        chasingEnemyBehaviour.onUpdate(0.016, testInputEvent);

        assertDoesNotThrow(() -> chasingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testNullGameEngineHandling() {
        chasingEnemyBehaviour.setGameEngine(null);

        assertDoesNotThrow(() -> chasingEnemyBehaviour.onInit());
        assertDoesNotThrow(() -> chasingEnemyBehaviour.onUpdate(0.016, testInputEvent));
    }

    @Test
    void testEmptyEnabledObjectsList() {
        gameEngine.destroyAll();

        chasingEnemyBehaviour.onInit();

        assertDoesNotThrow(() -> chasingEnemyBehaviour.onUpdate(0.016, testInputEvent));
        assertFalse(chasingEnemyBehaviour.isChasingPlayer());
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(300.0, 400.0, 0, 0.0, 1.0);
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
