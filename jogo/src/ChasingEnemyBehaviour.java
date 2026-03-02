import java.util.List;

/**
 * Comportamento de inimigo que persegue o jogador quando este se aproxima
 * dentro do alcance de detecção.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class ChasingEnemyBehaviour extends Behaviour {
    private final double detectionRange;
    private final double chaseSpeed;
    private final double patrolSpeed;
    private final double leftBound, rightBound;
    private boolean movingRight;
    private boolean chasingPlayer;
    private IGameObject player;
    private GameEngine gameEngine;

    /**
     * Cria um novo comportamento de inimigo perseguidor.
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     * @param detectionRange Alcance de detecção do jogador
     */
    public ChasingEnemyBehaviour(double leftBound, double rightBound, double detectionRange) {
        this.leftBound = leftBound;
        this.rightBound = rightBound;
        this.detectionRange = detectionRange;
        this.chaseSpeed = 150.0;
        this.patrolSpeed = 75.0;
        this.movingRight = true;
        this.chasingPlayer = false;
    }

    /**
     * Define o motor do jogo para acesso aos objectos.
     * @param engine Motor do jogo
     */
    public void setGameEngine(GameEngine engine) {
        this.gameEngine = engine;
    }

    /**
     * Inicializa o comportamento procurando o jogador.
     */
    @Override
    public void onInit() {
        player = findPlayer();
    }

    /**
     * Chamado quando o comportamento é activado.
     */
    @Override
    public void onEnabled() {}

    /**
     * Actualiza o comportamento a cada frame.
     * Gere a patrulha e a perseguição do jogador.
     * @param dt Delta time
     * @param input Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent input) {
        IGameObject self = gameObject();
        ITransform t = self.transform();
        Motion m = self.getMotion();

        if (player == null) {
            player = findPlayer();
        }

        boolean playerNearby = false;
        if (player != null) {
            double distanceToPlayer = Math.abs(player.transform().position().x() - t.position().x());
            playerNearby = distanceToPlayer <= detectionRange;
        }

        if (playerNearby && player != null) {
            chasingPlayer = true;
            double playerX = player.transform().position().x();
            double enemyX = t.position().x();

            if (playerX > enemyX) {
                m.vx = chaseSpeed;
            } else {
                m.vx = -chaseSpeed;
            }
        } else {
            chasingPlayer = false;
            if (movingRight) {
                m.vx = patrolSpeed;
                if (t.position().x() >= rightBound) {
                    movingRight = false;
                }
            } else {
                m.vx = -patrolSpeed;
                if (t.position().x() <= leftBound) {
                    movingRight = true;
                }
            }
        }

        double dx = m.vx * dt;
        double dy = m.vy * dt;
        t.move(new Ponto(dx, dy), 0);
        self.collider().update();
    }

    /**
     * Procura o jogador na lista de objectos activos.
     * @return O objecto jogador ou null se não encontrado
     */
    private IGameObject findPlayer() {
        if (gameEngine == null) return null;

        for (IGameObject obj : gameEngine.getEnabled()) {
            if (obj.name().equals("Player") || obj.name().toLowerCase().contains("player")) {
                return obj;
            }
        }
        return null;
    }

    /**
     * Gere colisões com outros objectos.
     * @param collided Lista de objectos com os quais colidiu
     */
    @Override
    public void onCollision(List<IGameObject> collided) {
        for (IGameObject obj : collided) {
            if (obj.name().equals("Player") || obj.name().toLowerCase().contains("player")) {
                System.out.println("Enemy collided with player!");
            }
        }
    }

    /**
     * Chamado quando o comportamento é destruído.
     */
    @Override
    public void onDestroy() {}

    /**
     * Verifica se o inimigo está a perseguir o jogador.
     * @return true se está a perseguir, false caso contrário
     */
    public boolean isChasingPlayer() {
        return chasingPlayer;
    }

    /**
     * Obtém o alcance de detecção do inimigo.
     * @return Alcance de detecção
     */
    public double getDetectionRange() {
        return detectionRange;
    }
}