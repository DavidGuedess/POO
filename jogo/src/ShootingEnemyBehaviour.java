import java.util.List;

/**
 * Comportamento de inimigo que dispara projécteis contra o jogador
 * quando este se encontra dentro do alcance de tiro.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class ShootingEnemyBehaviour extends Behaviour {
    private final double leftBound, rightBound;
    private final double shootRange;
    private final double shootInterval;
    private final double patrolSpeed;
    private boolean movingRight;
    private double shootTimer;
    private IGameObject player;
    private GameEngine gameEngine;

    /**
     * Cria um novo comportamento de inimigo atirador.
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     * @param shootRange Alcance de tiro
     * @param engine Motor do jogo para criar projécteis
     */
    public ShootingEnemyBehaviour(double leftBound, double rightBound, double shootRange, GameEngine engine) {
        this.leftBound = leftBound;
        this.rightBound = rightBound;
        this.shootRange = shootRange;
        this.shootInterval = 3.0; // Dispara a cada 3 segundos
        this.patrolSpeed = 60.0;
        this.movingRight = true;
        this.shootTimer = 0.0;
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
     * Actualiza o comportamento do inimigo atirador a cada frame.
     * Gere patrulhamento, detecção do jogador e sistema de tiro.
     * @param dt Delta time
     * @param input Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent input) {
        if (gameEngine == null) {
            return;
        }

        IGameObject self = gameObject();
        if (self == null) {
            return;
        }

        ITransform t = self.transform();
        Motion m = self.getMotion();

        if (t == null || m == null) {
            return;
        }

        if (player == null) {
            player = findPlayer();
        }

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

        shootTimer += dt;
        if (player != null && shootTimer >= shootInterval) {
            double distanceToPlayer = Math.abs(player.transform().position().x() - t.position().x());

            if (distanceToPlayer <= shootRange) {
                shootAtPlayer();
                shootTimer = 0.0;
            }
        }

        double dx = m.vx * dt;
        double dy = m.vy * dt;
        t.move(new Ponto(dx, dy), 0);

        if (self.collider() != null) {
            self.collider().update();
        }
    }

    /**
     * Dispara um projéctil na direcção do jogador.
     * Calcula a direcção baseada nas posições actuais.
     */
    private void shootAtPlayer() {
        if (player == null || gameEngine == null) {
            return;
        }

        IGameObject self = gameObject();
        if (self == null) {
            return;
        }

        ITransform enemyTransform = self.transform();
        ITransform playerTransform = player.transform();

        if (enemyTransform == null || playerTransform == null) {
            return;
        }

        double dx = playerTransform.position().x() - enemyTransform.position().x();
        double dy = playerTransform.position().y() - enemyTransform.position().y();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance == 0) {
            return;
        }

        dx /= distance;
        dy /= distance;

        double projectileSpeed = 200.0;
        double startX = enemyTransform.position().x();
        double startY = enemyTransform.position().y();

        try {
            // Cria projéctil
            Transform projectileTransform = new Transform(startX, startY, 0, 0, 1);
            Circulo projectileCollider = new Circulo(projectileTransform, 10.0);
            Motion projectileMotion = new Motion(dx * projectileSpeed, dy * projectileSpeed, 0, 0, 0);

            ProjectileBehaviour projectileBehaviour = new ProjectileBehaviour(5.0, gameEngine);

            GameObject projectile = new GameObject(
                    "EnemyProjectile" + System.currentTimeMillis(),
                    projectileTransform,
                    projectileCollider,
                    projectileMotion,
                    projectileBehaviour
            );

            gameEngine.add(projectile);
            System.out.println("Enemy fired projectile at player!");

        } catch (Exception e) {
            System.err.println("Error creating enemy projectile: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Procura o jogador na lista de objectos activos.
     * @return Objecto jogador ou null se não encontrado
     */
    private IGameObject findPlayer() {
        if (gameEngine == null) {
            return null;
        }

        try {
            List<IGameObject> enabledObjects = gameEngine.getEnabled();
            if (enabledObjects == null) {
                return null;
            }

            for (IGameObject obj : enabledObjects) {
                if (obj != null && obj.name() != null) {
                    String name = obj.name();
                    if (name.equals("Player") || name.toLowerCase().contains("player")) {
                        return obj;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error finding player: " + e.getMessage());
        }

        return null;
    }

    /**
     * Gere colisões com outros objectos.
     * @param collided Lista de objectos com os quais colidiu
     */
    @Override
    public void onCollision(List<IGameObject> collided) {
        if (collided == null) {
            return;
        }

        for (IGameObject obj : collided) {
            if (obj != null && obj.name() != null) {
                String name = obj.name();
                if (name.equals("Player") || name.toLowerCase().contains("player")) {
                    System.out.println("Shooting enemy collided with player!");
                }
            }
        }
    }

    /**
     * Chamado quando o comportamento é destruído.
     */
    @Override
    public void onDestroy() {}

    /**
     * Obtém o alcance de tiro do inimigo.
     * @return Alcance de tiro
     */
    public double getShootRange() {
        return shootRange;
    }

    /**
     * Obtém o intervalo entre disparos.
     * @return Intervalo entre disparos em segundos
     */
    public double getShootInterval() {
        return shootInterval;
    }

    /**
     * Verifica se o jogador está dentro do alcance de tiro.
     * @return true se o jogador estiver ao alcance
     */
    public boolean isPlayerInRange() {
        if (player == null || gameEngine == null) {
            return false;
        }

        IGameObject self = gameObject();
        if (self == null || self.transform() == null || player.transform() == null) {
            return false;
        }

        double distance = Math.abs(player.transform().position().x() - self.transform().position().x());
        return distance <= shootRange;
    }
}