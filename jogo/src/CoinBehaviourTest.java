import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class CoinBehaviourTest {
    private GameObject coin;
    private Transform coinTransform;
    private CoinBehaviour coinBehaviour;
    private double initialY;

    @BeforeEach
    void setUp() {
        initialY = 200.0;
        coinTransform = new Transform(100.0, initialY, 0, 0.0, 1.0);
        Circulo coinCollider = new Circulo(coinTransform, 15.0);
        coinBehaviour = new CoinBehaviour();

        coin = new GameObject("TestCoin", coinTransform, coinCollider,
                new Motion(0, 0, 0, 0, 0), coinBehaviour);
    }

    @Test
    void testOnInit() {
        coinBehaviour.onInit();

        assertDoesNotThrow(() -> coinBehaviour.onInit());
    }

    @Test
    void testOnUpdate() {
        coinBehaviour.onInit();

        double angleInicial = coinTransform.angle();
        double posicaoYInicial = coinTransform.position().y();

        coinBehaviour.onUpdate(0.016, null);

        assertNotEquals(angleInicial, coinTransform.angle());

        assertTrue(Math.abs(coinTransform.position().y() - initialY) <= 5.0);
    }

    @Test
    void testRotationOverTime() {
        coinBehaviour.onInit();

        double angleInicial = coinTransform.angle();

        for (int i = 0; i < 10; i++) {
            coinBehaviour.onUpdate(0.016, null);
        }

        assertTrue(Math.abs(coinTransform.angle() - angleInicial) > 10.0);
    }

    @Test
    void testHoverEffect() {
        coinBehaviour.onInit();

        double[] positionsY = new double[100];

        for (int i = 0; i < 100; i++) {
            coinBehaviour.onUpdate(0.016, null);
            positionsY[i] = coinTransform.position().y();
        }

        double minY = Arrays.stream(positionsY).min().orElse(0);
        double maxY = Arrays.stream(positionsY).max().orElse(0);

        assertTrue(maxY - minY > 0); // Deve haver movimento vertical
        assertTrue(maxY - minY <= 10.0); // Mas não deve ser excessivo
    }

    @Test
    void testCollisionWithPlayer() {
        Transform playerTransform = new Transform(100.0, 200.0, 0, 0.0, 1.0);
        Circulo playerCollider = new Circulo(playerTransform, 20.0);
        GameObject player = new GameObject("Player", playerTransform, playerCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        double posicaoInicialX = coinTransform.position().x();
        double posicaoInicialY = coinTransform.position().y();

        coinBehaviour.onCollision(Arrays.asList(player));

        double novaPosicaoX = coinTransform.position().x();
        double novaPosicaoY = coinTransform.position().y();

        assertTrue(novaPosicaoX > 5000 || novaPosicaoY > 5000); // Movida para longe
    }

    @Test
    void testCollisionWithNonPlayer() {
        Transform enemyTransform = new Transform(100.0, 200.0, 0, 0.0, 1.0);
        Circulo enemyCollider = new Circulo(enemyTransform, 20.0);
        GameObject enemy = new GameObject("Enemy", enemyTransform, enemyCollider,
                new Motion(0, 0, 0, 0, 0), new TestBehaviour());

        double posicaoInicialX = coinTransform.position().x();
        double posicaoInicialY = coinTransform.position().y();

        coinBehaviour.onCollision(Arrays.asList(enemy));

        assertEquals(posicaoInicialX, coinTransform.position().x(), 0.001);
        assertEquals(posicaoInicialY, coinTransform.position().y(), 0.001);
    }

    @Test
    void testMultipleCollisions() {
        GameObject player = createTestObject("Player");
        GameObject enemy = createTestObject("Enemy");
        GameObject platform = createTestObject("Platform");

        List<IGameObject> collisionList = Arrays.asList(enemy, platform, player);

        coinBehaviour.onCollision(collisionList);

        assertTrue(coinTransform.position().x() > 5000 || coinTransform.position().y() > 5000);
    }

    @Test
    void testCollectedStateDoesNotUpdate() {
        coinBehaviour.onInit();

        GameObject player = createTestObject("Player");
        coinBehaviour.onCollision(Arrays.asList(player));

        double posicaoX = coinTransform.position().x();
        double posicaoY = coinTransform.position().y();
        double angle = coinTransform.angle();

        coinBehaviour.onUpdate(0.016, null);

        assertEquals(posicaoX, coinTransform.position().x(), 0.001);
        assertEquals(posicaoY, coinTransform.position().y(), 0.001);
        assertEquals(angle, coinTransform.angle(), 0.001);
    }

    private GameObject createTestObject(String name) {
        Transform transform = new Transform(100.0, 200.0, 0, 0.0, 1.0);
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