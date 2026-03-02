import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class PontoTest {
    private Ponto ponto;

    @BeforeEach
    void setUp() {
        ponto = new Ponto(5.0, 3.0);
    }

    @Test
    void testConstrutorECoordenadas() {
        assertEquals(5.0, ponto.x());
        assertEquals(3.0, ponto.y());
    }

    @Test
    void testMove() {
        ponto.move(2.0, -1.0);
        assertEquals(7.0, ponto.x());
        assertEquals(2.0, ponto.y());
    }

    @Test
    void testDistance() {
        Ponto outroPonto = new Ponto(8.0, 7.0);
        double distancia = ponto.distance(outroPonto);
        assertEquals(5.0, distancia, 0.001);
    }

    @Test
    void testRotate() {
        Ponto pivot = new Ponto(0.0, 0.0);
        ponto.rotate(90.0, pivot);
        assertEquals(-3.0, ponto.x(), 0.001);
        assertEquals(5.0, ponto.y(), 0.001);
    }

    @Test
    void testScale() {
        Ponto pivot = new Ponto(0.0, 0.0);
        ponto.scale(2.0, pivot);
        assertEquals(10.0, ponto.x());
        assertEquals(6.0, ponto.y());
    }

    @Test
    void testToString() {
        String resultado = ponto.toString();
        assertEquals("(5,00,3,00)", resultado);
    }
}