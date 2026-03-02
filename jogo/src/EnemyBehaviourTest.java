import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class EnemyBehaviourTest {
    private GameObject enemy;
    private Transform transform;
    private Motion motion;
    private EnemyBehaviour enemyBehaviour;

    @BeforeEach
    void setUp() {
        transform = new Transform(300.0, 200.0, 0, 0.0, 1.0);
        motion = new Motion(0.0, 0.0, 0, 0.0, 0.0);
        Circulo collider = new Circulo(transform, 20.0);
        enemyBehaviour = new EnemyBehaviour(100.0, 500.0);

        enemy = new GameObject("TestEnemy", transform, collider, motion, enemyBehaviour);
    }

    @Test
    void testConstrutorComLimites() {
        EnemyBehaviour newEnemy = new EnemyBehaviour(50.0, 750.0);
        assertNotNull(newEnemy);
    }

    @Test
    void testMovimentoInicialParaDireita() {
        transform.move(new Ponto(-50.0, 0.0), 0);

        enemyBehaviour.onUpdate(0.016, null);

        assertEquals(100.0, motion.vx, 0.001);
        assertTrue(transform.position().x() > 250.0);
    }

    @Test
    void testMudancaDirecaoNaExtremidadeDireita() {
        transform.move(new Ponto(200.0, 0.0), 0);

        enemyBehaviour.onUpdate(0.016, null);

        enemyBehaviour.onUpdate(0.016, null);

        assertEquals(-100.0, motion.vx, 0.001);
    }

    @Test
    void testMudancaDirecaoNaExtremidadeEsquerda() {
        transform.move(new Ponto(-200.0, 0.0), 0);

        enemyBehaviour.onUpdate(0.016, null);
        enemyBehaviour.onUpdate(0.016, null);

        assertEquals(100.0, motion.vx, 0.001);
    }

    @Test
    void testMovimentoAplicado() {
        double posicaoInicialX = transform.position().x();

        enemyBehaviour.onUpdate(0.016, null);

        double novaPosicaoX = transform.position().x();
        assertNotEquals(posicaoInicialX, novaPosicaoX);
    }

    @Test
    void testColliderUpdate() {
        Circulo collider = (Circulo) enemy.collider();
        double posicaoInicialX = collider.centroid().x();

        enemyBehaviour.onUpdate(0.016, null);

        double novaPosicaoX = collider.centroid().x();
        assertNotEquals(posicaoInicialX, novaPosicaoX);
    }

    @Test
    void testPatrulhaCompleta() {
        double posicaoInicial = transform.position().x();

        for (int i = 0; i < 50; i++) {
            enemyBehaviour.onUpdate(0.016, null);
            if (motion.vx < 0) break;
        }

        assertFalse(motion.vx < 0);

        for (int i = 0; i < 100; i++) {
            enemyBehaviour.onUpdate(0.016, null);
            if (motion.vx > 0) break;
        }

        assertTrue(motion.vx > 0);
    }
}