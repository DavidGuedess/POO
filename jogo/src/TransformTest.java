import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class TransformTest {
    private Transform transform;

    @BeforeEach
    void setUp() {
        transform = new Transform(10.0, 20.0, 1, 45.0, 1.5);
    }

    @Test
    void testConstrutorEValoresIniciais() {
        assertEquals(10.0, transform.position().x());
        assertEquals(20.0, transform.position().y());
        assertEquals(1, transform.layer());
        assertEquals(45.0, transform.angle());
        assertEquals(1.5, transform.scale());
    }

    @Test
    void testMove() {
        Ponto deltaPos = new Ponto(5.0, -3.0);
        transform.move(deltaPos, 2);

        assertEquals(15.0, transform.position().x());
        assertEquals(17.0, transform.position().y());
        assertEquals(3, transform.layer());
    }

    @Test
    void testRotate() {
        transform.rotate(30.0);
        assertEquals(75.0, transform.angle());
    }

    @Test
    void testRotateComOverflow() {
        transform.rotate(320.0);
        assertEquals(5.0, transform.angle(), 0.001);
    }

    @Test
    void testRotateComAnguloNegativo() {
        transform.rotate(-50.0);
        assertEquals(355.0, transform.angle(), 0.001);
    }

    @Test
    void testScale() {
        transform.scale(0.5);
        assertEquals(2.0, transform.scale());
    }
}