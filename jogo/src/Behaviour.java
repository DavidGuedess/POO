import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Classe abstrata base para todos os comportamentos de objectos do jogo.
 * Implementa a interface IBehaviour com funcionalidades padrão.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public abstract class Behaviour implements IBehaviour
{
    protected IGameObject go;

    /**
     * Obtém o objecto do jogo associado a este comportamento.
     * @return O objecto do jogo
     */
    @Override
    public IGameObject gameObject()
    {
        return go;
    }

    /**
     * Define o objecto do jogo associado a este comportamento.
     * @param go O objecto do jogo a associar
     */
    @Override
    public void gameObject(IGameObject go)
    {
        this.go = go;
    }

    /**
     * Chamado quando o comportamento é inicializado.
     * Implementação padrão vazia.
     */
    @Override public void onInit()
    {

    }

    /**
     * Chamado quando o comportamento é activado.
     * Implementação padrão vazia.
     */
    @Override public void onEnabled()
    {

    }

    /**
     * Chamado quando o comportamento é desactivado.
     * Implementação padrão vazia.
     */
    @Override public void onDisabled()
    {

    }

    /**
     * Chamado quando o comportamento é destruído.
     * Implementação padrão vazia.
     */
    @Override public void onDestroy()
    {

    }

    /**
     * Chamado a cada frame para actualizar o comportamento.
     * Aplica movimento básico ao objecto.
     * @param dt Delta time (tempo decorrido desde a última actualização)
     * @param ie Evento de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie)
    {
        Motion m = go.getMotion();
        go.transform().move(new Ponto(m.vx * dt, m.vy * dt), m.dLayer);
        go.transform().rotate(m.dTheta * dt);
        go.transform().scale(m.dScale * dt);
        go.collider().update();
    }

    /**
     * Chamado quando ocorre uma colisão com outros objectos.
     * Implementação padrão vazia.
     * @param others Lista de objectos com os quais colidiu
     */
    @Override
    public void onCollision(List<IGameObject> others)
    {

    }

    /**
     * Classe de testes para o comportamento de checkpoint.
     */
    static class CheckpointBehaviourTest {
        private GameObject checkpoint;
        private CheckpointBehaviour checkpointBehaviour;

        /**
         * Configura o ambiente de teste antes de cada teste.
         */
        @BeforeEach
        void setUp() {
            Transform checkpointTransform = new Transform(300.0, 400.0, 0, 0.0, 1.0);
            List<Ponto> vertices = Arrays.asList(
                    new Ponto(-15.0, -30.0),
                    new Ponto(-15.0,  30.0),
                    new Ponto( 15.0,  30.0),
                    new Ponto( 15.0, -30.0)
            );
            Poligono checkpointCollider = new Poligono(checkpointTransform, vertices);
            checkpointBehaviour = new CheckpointBehaviour();

            checkpoint = new GameObject("TestCheckpoint", checkpointTransform, checkpointCollider,
                    new Motion(0, 0, 0, 0, 0), checkpointBehaviour);
        }

        /**
         * Testa se o checkpoint inicia no estado não activado.
         */
        @Test
        void testEstadoInicialNaoAtivado() {
            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa a actualização do checkpoint.
         */
        @Test
        void testOnUpdate() {
            assertDoesNotThrow(() -> checkpointBehaviour.onUpdate(0.016, null));
            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa a actualização quando o checkpoint está activado.
         */
        @Test
        void testOnUpdateWhenActivated() {
            GameObject player = createTestObject("Player");
            checkpointBehaviour.onCollision(Arrays.asList(player));

            Assertions.assertTrue(checkpointBehaviour.isActivated());

            assertDoesNotThrow(() -> checkpointBehaviour.onUpdate(0.016, null));

            Assertions.assertTrue(checkpointBehaviour.isActivated());
        }

        /**
         * Testa a activação com o jogador.
         */
        @Test
        void testActivationWithPlayer() {
            GameObject player = createTestObject("Player");

            checkpointBehaviour.onCollision(Arrays.asList(player));

            Assertions.assertTrue(checkpointBehaviour.isActivated());
        }

        /**
         * Testa que não há activação com objectos que não são o jogador.
         */
        @Test
        void testNoActivationWithNonPlayer() {
            GameObject enemy = createTestObject("Enemy");

            checkpointBehaviour.onCollision(Arrays.asList(enemy));

            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa que não há activação com plataformas.
         */
        @Test
        void testNoActivationWithPlatform() {
            GameObject platform = createTestObject("Platform");

            checkpointBehaviour.onCollision(Arrays.asList(platform));

            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa dupla activação.
         */
        @Test
        void testDoubleActivation() {
            GameObject player = createTestObject("Player");

            checkpointBehaviour.onCollision(Arrays.asList(player));
            Assertions.assertTrue(checkpointBehaviour.isActivated());

            assertDoesNotThrow(() -> checkpointBehaviour.onCollision(Arrays.asList(player)));
            Assertions.assertTrue(checkpointBehaviour.isActivated());
        }

        /**
         * Testa múltiplos objectos incluindo o jogador.
         */
        @Test
        void testMultipleObjectsWithPlayer() {
            GameObject enemy = createTestObject("Enemy");
            GameObject player = createTestObject("Player");
            GameObject platform = createTestObject("Platform");

            List<IGameObject> objects = Arrays.asList(enemy, platform, player);

            checkpointBehaviour.onCollision(objects);

            Assertions.assertTrue(checkpointBehaviour.isActivated());
        }

        /**
         * Testa múltiplos objectos sem o jogador.
         */
        @Test
        void testMultipleObjectsWithoutPlayer() {
            GameObject enemy = createTestObject("Enemy");
            GameObject platform = createTestObject("Platform");
            GameObject coin = createTestObject("Coin");

            List<IGameObject> objects = Arrays.asList(enemy, platform, coin);

            checkpointBehaviour.onCollision(objects);

            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa jogador com capitalização diferente.
         */
        @Test
        void testPlayerWithDifferentCase() {
            GameObject player = createTestObject("PLAYER");

            checkpointBehaviour.onCollision(Arrays.asList(player));

            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa objectos com "Player" no nome.
         */
        @Test
        void testPlayerInName() {
            GameObject playerLike = createTestObject("PlayerController");

            checkpointBehaviour.onCollision(Arrays.asList(playerLike));

            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Testa lista de colisão vazia.
         */
        @Test
        void testEmptyCollisionList() {
            checkpointBehaviour.onCollision(Arrays.asList());

            Assertions.assertFalse(checkpointBehaviour.isActivated());
        }

        /**
         * Cria um objecto de teste com o nome especificado.
         * @param name Nome do objecto
         * @return Objecto do jogo criado
         */
        private GameObject createTestObject(String name) {
            Transform transform = new Transform(300.0, 400.0, 0, 0.0, 1.0);
            Circulo collider = new Circulo(transform, 20.0);
            return new GameObject(name, transform, collider,
                    new Motion(0, 0, 0, 0, 0), new TestBehaviour());
        }

        /**
         * Comportamento de teste simples.
         */
        private static class TestBehaviour extends Behaviour {
            @Override
            public void onUpdate(double dt, IInputEvent ie) {}

            @Override
            public void onCollision(List<IGameObject> others) {}
        }
    }
}