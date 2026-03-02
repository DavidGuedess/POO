import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class GameObjectTest {

    private static class TestBehaviour extends Behaviour {
        private boolean initCalled = false;
        private boolean enabledCalled = false;
        private int updateCount = 0;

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

        public boolean wasInitCalled() { return initCalled; }
        public boolean wasEnabledCalled() { return enabledCalled; }
        public int getUpdateCount() { return updateCount; }
    }

    private GameObject gameObject;
    private Transform transform;
    private Circulo collider;
    private Motion motion;
    private TestBehaviour behaviour;

    @BeforeEach
    void setUp() {
        transform = new Transform(10.0, 20.0, 1, 45.0, 1.5);
        collider = new Circulo(transform, 5.0);
        motion = new Motion(100.0, -50.0, 2, 45.0, 0.5);
        behaviour = new TestBehaviour();

        gameObject = new GameObject("TestObject", transform, collider, motion, behaviour);
    }

    @Test
    void testConstrutorEPropriedades() {
        assertEquals("TestObject", gameObject.name());
        assertEquals(transform, gameObject.transform());
        assertEquals(collider, gameObject.collider());
        assertEquals(motion, gameObject.getMotion());
        assertEquals(behaviour, gameObject.behaviour());
    }

    @Test
    void testSetName() {
        gameObject.setName("NovoNome");
        assertEquals("NovoNome", gameObject.name());
    }

    @Test
    void testToString() {
        String resultado = gameObject.toString();
        assertTrue(resultado.contains("TestObject"));
        assertTrue(resultado.contains("5,00"));
    }

    @Test
    void testBehaviourInitialization() {
        assertTrue(behaviour.wasInitCalled());
    }

    @Test
    void testConstrutorSemBehaviour() {
        GameObject simpleObject = new GameObject("Simple", transform, collider, motion);
        assertEquals("Simple", simpleObject.name());
        assertEquals(transform, simpleObject.transform());
        assertEquals(collider, simpleObject.collider());
        assertEquals(motion, simpleObject.getMotion());
        assertNull(simpleObject.behaviour());
    }
}