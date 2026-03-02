import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class CheckpointBehaviourTest {
    private GameObject checkpoint;
    private CheckpointBehaviour checkpointBehaviour;

    @BeforeEach
    void setUp() {
        Transform checkpointTransform = new Transform(300.0, 400.0, 0, 0.0, 1.0);
        List<Ponto> vertices = Arrays.asList(
                new Ponto(-15.0, -30.0),
                new Ponto(-15.0,  30.0),
                new Ponto( 15.0,  30.0),
                new Ponto( 15.0, -30.0)
        );
        Poligono checkpointCollider = new Poligono(checkpointTransform, vertices);
        checkpointBehaviour = new CheckpointBehaviour();

        checkpoint = new GameObject("TestCheckpoint", checkpointTransform, checkpointCollider,
                new Motion(0, 0, 0, 0, 0), checkpointBehaviour);
    }

    @Test
    void testEstadoInicialNaoAtivado() {
        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testOnUpdate() {
        assertDoesNotThrow(() -> checkpointBehaviour.onUpdate(0.016, null));

        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testOnUpdateWhenActivated() {
        GameObject player = createTestObject("Player");
        checkpointBehaviour.onCollision(Arrays.asList(player));

        assertTrue(checkpointBehaviour.isActivated());

        assertDoesNotThrow(() -> checkpointBehaviour.onUpdate(0.016, null));

        assertTrue(checkpointBehaviour.isActivated());
    }

    @Test
    void testActivationWithPlayer() {
        GameObject player = createTestObject("Player");

        checkpointBehaviour.onCollision(Arrays.asList(player));

        assertTrue(checkpointBehaviour.isActivated());
    }

    @Test
    void testNoActivationWithNonPlayer() {
        GameObject enemy = createTestObject("Enemy");

        checkpointBehaviour.onCollision(Arrays.asList(enemy));

        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testNoActivationWithPlatform() {
        GameObject platform = createTestObject("Platform");

        checkpointBehaviour.onCollision(Arrays.asList(platform));

        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testDoubleActivation() {
        GameObject player = createTestObject("Player");

        checkpointBehaviour.onCollision(Arrays.asList(player));
        assertTrue(checkpointBehaviour.isActivated());

        assertDoesNotThrow(() -> checkpointBehaviour.onCollision(Arrays.asList(player)));
        assertTrue(checkpointBehaviour.isActivated());
    }

    @Test
    void testMultipleObjectsWithPlayer() {
        GameObject enemy = createTestObject("Enemy");
        GameObject player = createTestObject("Player");
        GameObject platform = createTestObject("Platform");

        List<IGameObject> objects = Arrays.asList(enemy, platform, player);

        checkpointBehaviour.onCollision(objects);

        assertTrue(checkpointBehaviour.isActivated());
    }

    @Test
    void testMultipleObjectsWithoutPlayer() {
        GameObject enemy = createTestObject("Enemy");
        GameObject platform = createTestObject("Platform");
        GameObject coin = createTestObject("Coin");

        List<IGameObject> objects = Arrays.asList(enemy, platform, coin);

        checkpointBehaviour.onCollision(objects);

        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testPlayerWithDifferentCase() {
        GameObject player = createTestObject("PLAYER");

        checkpointBehaviour.onCollision(Arrays.asList(player));

        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testPlayerInName() {
        GameObject playerLike = createTestObject("PlayerController");

        checkpointBehaviour.onCollision(Arrays.asList(playerLike));

        assertFalse(checkpointBehaviour.isActivated());
    }

    @Test
    void testEmptyCollisionList() {
        checkpointBehaviour.onCollision(Arrays.asList());

        assertFalse(checkpointBehaviour.isActivated());
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(300.0, 400.0, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 20.0);
        return new GameObject(name, transform, collider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());
    }

    private static class TestBehaviour extends Behaviour {
        @Override
        public void onUpdate(double dt, IInputEvent ie) {}

        @Override
        public void onCollision(List<IGameObject> others) {}
    }
}