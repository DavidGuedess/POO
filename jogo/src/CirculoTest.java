import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class CirculoTest {
    private Transform transform;
    private Circulo circulo;

    @BeforeEach
    void setUp() {
        transform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        circulo = new Circulo(transform, 5.0);
    }

    @Test
    void testConstrutorComRaioValido() {
        assertEquals(5.0, circulo.getR());
    }

    @Test
    void testConstrutorComRaioInvalido() {
        Transform testTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);

        assertThrows(IllegalArgumentException.class, () -> {
            new Circulo(testTransform, 0.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Circulo(testTransform, -1.0);
        });
    }

    @Test
    void testPerimetro() {
        double perimetroEsperado = 2 * Math.PI * 5.0;
        assertEquals(perimetroEsperado, circulo.perimetro(), 0.001);
    }

    @Test
    void testArea() {
        double areaEsperada = Math.PI * 25.0;
        assertEquals(areaEsperada, circulo.area(), 0.001);
    }

    @Test
    void testCentroid() {
        Ponto centro = circulo.centroid();
        assertEquals(0.0, centro.x());
        assertEquals(0.0, centro.y());
    }

    @Test
    void testColisaoComOutroCirculo() {
        Transform outroTransform = new Transform(8.0, 0.0, 0, 0.0, 1.0);
        Circulo outroCirculo = new Circulo(outroTransform, 4.0);

        assertTrue(circulo.collidesWith(outroCirculo));
    }

    @Test
    void testSemColisaoComCirculoDistante() {
        Transform outroTransform = new Transform(20.0, 0.0, 0, 0.0, 1.0);
        Circulo outroCirculo = new Circulo(outroTransform, 3.0);

        assertFalse(circulo.collidesWith(outroCirculo));
    }

    @Test
    void testToString() {
        String resultado = circulo.toString();
        assertTrue(resultado.contains("5,00"));
    }

    @Test
    void testUpdate() {
        transform.scale(1.0);
        circulo.update();

        assertEquals(10.0, circulo.getR(), 0.001);
    }
}