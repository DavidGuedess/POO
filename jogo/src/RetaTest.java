import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class RetaTest {
    private Reta reta;
    private Ponto p1, p2;

    @BeforeEach
    void setUp() {
        p1 = new Ponto(0.0, 0.0);
        p2 = new Ponto(10.0, 0.0);
        reta = new Reta(p1, p2);
    }

    @Test
    void testConstrutorComPontosValidos() {
        assertEquals(p1, reta.getP1());
        assertEquals(p2, reta.getP2());
    }

    @Test
    void testConstrutorComPontosIguais() {
        Ponto pontoA = new Ponto(5.0, 5.0);
        Ponto pontoB = new Ponto(5.0, 5.0);

        assertThrows(IllegalArgumentException.class, () -> {
            new Reta(pontoA, pontoB);
        });
    }

    @Test
    void testColinearComPontoNaLinha() {
        Ponto pontoNaLinha = new Ponto(5.0, 0.0);
        assertTrue(reta.colinear(pontoNaLinha));
    }

    @Test
    void testColinearComPontoForaDaLinha() {
        Ponto pontoFora = new Ponto(5.0, 5.0);
        assertFalse(reta.colinear(pontoFora));
    }

    @Test
    void testIntersecaoComOutraReta() {
        Reta outraReta = new Reta(new Ponto(5.0, -5.0), new Ponto(5.0, 5.0));
        assertTrue(reta.intersecta(outraReta));
    }

    @Test
    void testSemIntersecaoComRetaParalela() {
        Reta retaParalela = new Reta(new Ponto(0.0, 5.0), new Ponto(10.0, 5.0));
        assertFalse(reta.intersecta(retaParalela));
    }

    @Test
    void testIntersecaoComCirculo() {
        Transform transform = new Transform(5.0, 0.0, 0, 0.0, 1.0);
        Circulo circulo = new Circulo(transform, 2.0);
        assertTrue(reta.intersecta(circulo));
    }

    @Test
    void testSemIntersecaoComCirculoDistante() {
        Transform transform = new Transform(5.0, 10.0, 0, 0.0, 1.0);
        Circulo circulo = new Circulo(transform, 2.0);
        assertFalse(reta.intersecta(circulo));
    }
}