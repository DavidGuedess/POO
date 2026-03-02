import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class GameEngineTest {

    private static class TestBehaviour extends Behaviour {
        private int updateCount = 0;
        private boolean initCalled = false;
        private boolean enabledCalled = false;

        @Override
        public void onInit() {
            initCalled = true;
        }

        @Override
        public void onEnabled() {
            enabledCalled = true;
        }

        @Override
        public void onUpdate(double dt, IInputEvent ie) {
            updateCount++;
        }

        @Override
        public void onCollision(List<IGameObject> others) {
        }

        public int getUpdateCount() { return updateCount; }
        public boolean wasInitCalled() { return initCalled; }
        public boolean wasEnabledCalled() { return enabledCalled; }
    }

    private GameEngine gameEngine;
    private GameObject testObject;
    private TestBehaviour testBehaviour;

    @BeforeEach
    void setUp() {
        gameEngine = new GameEngine(800, 600);

        Transform transform = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo collider = new Circulo(transform, 10.0);
        Motion motion = new Motion(0.0, 0.0, 0, 0.0, 0.0);
        testBehaviour = new TestBehaviour();

        testObject = new GameObject("TestObject", transform, collider, motion, testBehaviour);
    }

    @Test
    void testConstrutorComDimensoes() {
        GameEngine engine = new GameEngine(1024, 768);
        assertNotNull(engine);
    }

    @Test
    void testConstrutorPadrao() {
        GameEngine engine = new GameEngine();
        assertNotNull(engine);
    }

    @Test
    void testAddEnabled() {
        gameEngine.addEnabled(testObject);

        assertTrue(gameEngine.isEnabled(testObject));
        assertTrue(testBehaviour.wasInitCalled());
        assertTrue(testBehaviour.wasEnabledCalled());
    }

    @Test
    void testAdd() {
        gameEngine.add(testObject);
        assertTrue(gameEngine.isEnabled(testObject));
    }

    @Test
    void testDestroy() {
        gameEngine.addEnabled(testObject);
        assertTrue(gameEngine.isEnabled(testObject));

        gameEngine.destroy(testObject);
        assertFalse(gameEngine.isEnabled(testObject));
    }

    @Test
    void testDestroyAll() {
        gameEngine.addEnabled(testObject);
        assertTrue(gameEngine.isEnabled(testObject));

        gameEngine.destroyAll();
        assertFalse(gameEngine.isEnabled(testObject));
    }

    @Test
    void testGetEnabled() {
        gameEngine.addEnabled(testObject);
        List<IGameObject> enabled = gameEngine.getEnabled();

        assertEquals(1, enabled.size());
        assertTrue(enabled.contains(testObject));
    }

    @Test
    void testSimulateFrame() {
        gameEngine.addEnabled(testObject);
        int initialUpdateCount = testBehaviour.getUpdateCount();

        gameEngine.simulateFrame();

        assertEquals(initialUpdateCount + 1, testBehaviour.getUpdateCount());
    }

    @Test
    void testSimulateMultipleFrames() {
        gameEngine.addEnabled(testObject);
        int initialUpdateCount = testBehaviour.getUpdateCount();

        gameEngine.simulateFrames(5);

        assertEquals(initialUpdateCount + 5, testBehaviour.getUpdateCount());
    }

    @Test
    void testCollisionDetection() {
        Transform transform1 = new Transform(100.0, 100.0, 0, 0.0, 1.0);
        Circulo collider1 = new Circulo(transform1, 20.0);
        TestBehaviour behaviour1 = new TestBehaviour();
        GameObject obj1 = new GameObject("Obj1", transform1, collider1, new Motion(0,0,0,0,0), behaviour1);

        Transform transform2 = new Transform(110.0, 100.0, 0, 0.0, 1.0);
        Circulo collider2 = new Circulo(transform2, 20.0);
        TestBehaviour behaviour2 = new TestBehaviour();
        GameObject obj2 = new GameObject("Obj2", transform2, collider2, new Motion(0,0,0,0,0), behaviour2);

        gameEngine.addEnabled(obj1);
        gameEngine.addEnabled(obj2);

        gameEngine.simulateFrame();

        assertTrue(behaviour1.getUpdateCount() > 0);
        assertTrue(behaviour2.getUpdateCount() > 0);
    }
}