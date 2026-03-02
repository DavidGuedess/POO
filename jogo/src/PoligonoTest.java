import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Arrays;

class PoligonoTest {
    private Transform transform;
    private Poligono poligono;
    private List<Ponto> vertices;

    @BeforeEach
    void setUp() {
        transform = new Transform(0.0, 0.0, 0, 0.0, 1.0);

        vertices = Arrays.asList(
                new Ponto(-2.0, -1.0),
                new Ponto(-2.0,  1.0),
                new Ponto( 2.0,  1.0),
                new Ponto( 2.0, -1.0)
        );

        poligono = new Poligono(transform, vertices);
    }

    @Test
    void testConstrutorComVerticesValidos() {
        List<Ponto> verticesRetornados = poligono.getVertices();
        assertEquals(4, verticesRetornados.size());
    }

    @Test
    void testConstrutorComPoucosVertices() {
        List<Ponto> verticesInsuficientes = Arrays.asList(
                new Ponto(0.0, 0.0),
                new Ponto(1.0, 0.0)
        );

        Transform testTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        assertThrows(IllegalArgumentException.class, () -> {
            new Poligono(testTransform, verticesInsuficientes);
        });
    }

    @Test
    void testPerimetro() {
        double perimetroEsperado = 12.0;
        assertEquals(perimetroEsperado, poligono.perimetro(), 0.001);
    }

    @Test
    void testArea() {
        double areaEsperada = 8.0;
        assertEquals(areaEsperada, poligono.area(), 0.001);
    }

    @Test
    void testConstrutorComString() {
        Transform testTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        String parametros = "-1 -1 -1 1 1 1 1 -1";
        Poligono poligonoString = new Poligono(testTransform, parametros);

        assertEquals(4, poligonoString.getVertices().size());
    }

    @Test
    void testColisaoComCirculo() {
        Transform circleTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        Circulo circulo = new Circulo(circleTransform, 1.5);
        assertTrue(poligono.collidesWith(circulo));
    }

    @Test
    void testSemColisaoComCirculoDistante() {
        Transform circleTransform = new Transform(10.0, 0.0, 0, 0.0, 1.0);
        Circulo circulo = new Circulo(circleTransform, 1.0);
        assertFalse(poligono.collidesWith(circulo));
    }

    @Test
    void testColisaoComOutroPoligono() {
        List<Ponto> outrosVertices = Arrays.asList(
                new Ponto(-1.0, -0.5),
                new Ponto(-1.0,  0.5),
                new Ponto( 3.0,  0.5),
                new Ponto( 2.0, -0.5)
        );

        Transform outroTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        Poligono outroPoligono = new Poligono(outroTransform, outrosVertices);
        assertTrue(poligono.collidesWith(outroPoligono));
    }

    @Test
    void testSemColisaoComPoligonoDistante() {
        List<Ponto> outrosVertices = Arrays.asList(
                new Ponto(10.0, 10.0),
                new Ponto(10.0, 11.0),
                new Ponto(11.0, 11.0),
                new Ponto(11.0, 10.0)
        );

        Transform outroTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        Poligono outroPoligono = new Poligono(outroTransform, outrosVertices);
        assertFalse(poligono.collidesWith(outroPoligono));
    }

    @Test
    void testUpdate() {
        poligono.update();
        assertTrue(true);
    }

    @Test
    void testToString() {
        String resultado = poligono.toString();
        assertNotNull(resultado);
        assertTrue(resultado.length() > 0);
    }

    @Test
    void testVerticesColineares() {
        List<Ponto> verticesColineares = Arrays.asList(
                new Ponto(0.0, 0.0),
                new Ponto(1.0, 0.0),
                new Ponto(2.0, 0.0),
                new Ponto(2.0, 1.0)
        );

        Transform testTransform = new Transform(0.0, 0.0, 0, 0.0, 1.0);
        assertThrows(IllegalArgumentException.class, () -> {
            new Poligono(testTransform, verticesColineares);
        });
    }
}