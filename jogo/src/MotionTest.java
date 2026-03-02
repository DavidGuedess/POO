import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class MotionTest {
    private Motion motion;

    @BeforeEach
    void setUp() {
        motion = new Motion(100.0, -50.0, 2, 45.0, 0.5);
    }

    @Test
    void testConstrutorEValores() {
        assertEquals(100.0, motion.vx);
        assertEquals(-50.0, motion.vy);
        assertEquals(2, motion.dLayer);
        assertEquals(45.0, motion.dTheta);
        assertEquals(0.5, motion.dScale);
    }

    @Test
    void testModificacaoVelocidade() {
        motion.vx = 200.0;
        motion.vy = 75.0;

        assertEquals(200.0, motion.vx);
        assertEquals(75.0, motion.vy);
    }
}