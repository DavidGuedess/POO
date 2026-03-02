import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class PlatformBehaviourTest {
    private GameObject platform;
    private Transform platformTransform;
    private PlatformBehaviour platformBehaviour;

    @BeforeEach
    void setUp() {
        platformTransform = new Transform(400.0, 500.0, 0, 0.0, 1.0);
        List<Ponto> vertices = Arrays.asList(
                new Ponto(-50.0, -10.0),
                new Ponto(-50.0,  10.0),
                new Ponto( 50.0,  10.0),
                new Ponto( 50.0, -10.0)
        );
        Poligono platformCollider = new Poligono(platformTransform, vertices);
        platformBehaviour = new PlatformBehaviour();

        platform = new GameObject("TestPlatform", platformTransform, platformCollider,
                new Motion(0, 0, 0, 0, 0), platformBehaviour);
    }

    @Test
    void testOnInit() {
        assertDoesNotThrow(() -> platformBehaviour.onInit());
    }

    @Test
    void testOnUpdate() {
        double initialX = platformTransform.position().x();
        double initialY = platformTransform.position().y();
        double initialAngle = platformTransform.angle();
        double initialScale = platformTransform.scale();

        platformBehaviour.onUpdate(0.016, null);

        assertEquals(initialX, platformTransform.position().x());
        assertEquals(initialY, platformTransform.position().y());
        assertEquals(initialAngle, platformTransform.angle());
        assertEquals(initialScale, platformTransform.scale());
    }

    @Test
    void testOnUpdateMultipleTimes() {
        double initialX = platformTransform.position().x();
        double initialY = platformTransform.position().y();

        for (int i = 0; i < 100; i++) {
            platformBehaviour.onUpdate(0.016, null);
        }

        assertEquals(initialX, platformTransform.position().x());
        assertEquals(initialY, platformTransform.position().y());
    }

    @Test
    void testOnCollisionWithPlayer() {
        GameObject player = createTestObject("Player");

        assertDoesNotThrow(() -> platformBehaviour.onCollision(Arrays.asList(player)));

        assertEquals(400.0, platformTransform.position().x());
        assertEquals(500.0, platformTransform.position().y());
    }

    @Test
    void testOnCollisionWithEnemy() {
        GameObject enemy = createTestObject("Enemy");

        assertDoesNotThrow(() -> platformBehaviour.onCollision(Arrays.asList(enemy)));
    }

    @Test
    void testOnCollisionWithMultipleObjects() {
        GameObject player = createTestObject("Player");
        GameObject enemy = createTestObject("Enemy");
        GameObject coin = createTestObject("Coin");

        List<IGameObject> objects = Arrays.asList(player, enemy, coin);

        assertDoesNotThrow(() -> platformBehaviour.onCollision(objects));

        assertEquals(400.0, platformTransform.position().x());
        assertEquals(500.0, platformTransform.position().y());
    }

    @Test
    void testOnCollisionWithEmptyList() {
        assertDoesNotThrow(() -> platformBehaviour.onCollision(Arrays.asList()));
    }

    @Test
    void testCombinedOperations() {
        GameObject player = createTestObject("Player");

        platformBehaviour.onInit();

        for (int i = 0; i < 10; i++) {
            platformBehaviour.onUpdate(0.016, null);
        }

        platformBehaviour.onCollision(Arrays.asList(player));

        for (int i = 0; i < 10; i++) {
            platformBehaviour.onUpdate(0.016, null);
        }

        assertEquals(400.0, platformTransform.position().x());
        assertEquals(500.0, platformTransform.position().y());
        assertEquals(0.0, platformTransform.angle());
        assertEquals(1.0, platformTransform.scale());
    }

    @Test
    void testPlatformStability() {
        double initialX = platformTransform.position().x();
        double initialY = platformTransform.position().y();
        double initialAngle = platformTransform.angle();
        double initialScale = platformTransform.scale();

        for (int i = 0; i < 1000; i++) {
            platformBehaviour.onUpdate(0.016, null);

            if (i % 100 == 0) {
                GameObject obj = createTestObject("TestObject" + i);
                platformBehaviour.onCollision(Arrays.asList(obj));
            }
        }

        assertEquals(initialX, platformTransform.position().x(), 0.001);
        assertEquals(initialY, platformTransform.position().y(), 0.001);
        assertEquals(initialAngle, platformTransform.angle(), 0.001);
        assertEquals(initialScale, platformTransform.scale(), 0.001);
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(400.0, 450.0, 0, 0.0, 1.0); // Próximo à plataforma
        Circulo collider = new Circulo(transform, 15.0);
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