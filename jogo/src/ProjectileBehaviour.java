import java.util.List;

/**
 * Comportamento simples para projécteis disparados por inimigos.
 * Gere o movimento, tempo de vida e colisões dos projécteis.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class ProjectileBehaviour extends Behaviour {
    private final double lifetime;
    private double timeAlive;
    private boolean markedForDestruction = false;
    private GameEngine gameEngine;

    /**
     * Cria um novo comportamento de projéctil.
     * @param lifetime Tempo de vida do projéctil em segundos
     * @param gameEngine Motor do jogo para remoção do projéctil
     */
    public ProjectileBehaviour(double lifetime, GameEngine gameEngine) {
        this.lifetime = lifetime;
        this.timeAlive = 0.0;
        this.gameEngine = gameEngine;
    }

    /**
     * Inicializa o comportamento do projéctil.
     */
    @Override
    public void onInit() {}

    /**
     * Chamado quando o comportamento é activado.
     */
    @Override
    public void onEnabled() {}

    /**
     * Actualiza o comportamento do projéctil a cada frame.
     * Gere movimento, tempo de vida e limites do ecrã.
     * @param dt Delta time
     * @param input Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent input) {
        if (markedForDestruction) {
            return;
        }

        IGameObject self = gameObject();
        if (self == null) {
            return;
        }

        ITransform t = self.transform();
        Motion m = self.getMotion();

        if (t == null || m == null) {
            destroyProjectile();
            return;
        }

        timeAlive += dt;
        if (timeAlive >= lifetime) {
            destroyProjectile();
            return;
        }

        double x = t.position().x();
        double y = t.position().y();

        if (x < -100 || x > 1000 || y < -100 || y > 800) {
            destroyProjectile();
            return;
        }

        try {
            double dx = m.vx * dt;
            double dy = m.vy * dt;
            t.move(new Ponto(dx, dy), 0);

            if (self.collider() != null) {
                self.collider().update();
            }
        } catch (Exception e) {
            System.err.println("Error updating projectile: " + e.getMessage());
            destroyProjectile();
        }
    }

    /**
     * Gere colisões com outros objectos.
     * O projéctil é destruído ao colidir com jogador ou plataformas.
     * @param collided Lista de objectos com os quais colidiu
     */
    @Override
    public void onCollision(List<IGameObject> collided) {
        if (markedForDestruction || collided == null) {
            return;
        }

        for (IGameObject obj : collided) {
            if (obj == null || obj.name() == null) {
                continue;
            }

            String name = obj.name();

            if (name.equals("Player") || name.toLowerCase().contains("player")) {
                System.out.println("Projectile hit player!");
                destroyProjectile();
                break;
            } else if (name.startsWith("Platform") || name.startsWith("MovingPlatform")) {
                System.out.println("Projectile hit platform!");
                destroyProjectile();
                break;
            }
        }
    }

    /**
     * Destrói o projéctil removendo-o do motor do jogo.
     * Marca o projéctil para destruição para evitar múltiplas chamadas.
     */
    private void destroyProjectile() {
        if (markedForDestruction) {
            return;
        }

        markedForDestruction = true;

        try {
            IGameObject self = gameObject();
            if (self != null && gameEngine != null) {
                gameEngine.destroy(self);
            } else if (self != null) {
                // Fallback: move o projéctil para fora do ecrã
                ITransform transform = self.transform();
                if (transform != null) {
                    transform.move(new Ponto(10000, 10000), 0);
                }
            }
        } catch (Exception e) {
            System.err.println("Error destroying projectile: " + e.getMessage());
        }
    }

    /**
     * Chamado quando o comportamento é destruído.
     */
    @Override
    public void onDestroy() {
        System.out.println("Projectile destroyed");
        markedForDestruction = true;
    }

    /**
     * Obtém o tempo que o projéctil está vivo.
     * @return Tempo vivo em segundos
     */
    public double getTimeAlive() {
        return timeAlive;
    }

    /**
     * Obtém o tempo de vida máximo do projéctil.
     * @return Tempo de vida em segundos
     */
    public double getLifetime() {
        return lifetime;
    }

    /**
     * Verifica se o projéctil está marcado para destruição.
     * @return true se marcado para destruição
     */
    public boolean isMarkedForDestruction() {
        return markedForDestruction;
    }
}