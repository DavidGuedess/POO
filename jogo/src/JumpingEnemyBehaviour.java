import java.util.List;

/**
 * Comportamento de inimigo que salta verticalmente em intervalos regulares
 * enquanto patrulha entre dois pontos horizontalmente.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class JumpingEnemyBehaviour extends Behaviour {
    private final double leftBound, rightBound;
    private final double jumpForce;
    private final double jumpInterval;
    private final double patrolSpeed;
    private boolean movingRight;
    private double jumpTimer;
    private boolean isGrounded;
    private final double gravity;

    /** Buffer para detecção de chão */
    private double groundCheckBuffer = 10.0;

    /**
     * Cria um novo comportamento de inimigo saltador.
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     */
    public JumpingEnemyBehaviour(double leftBound, double rightBound) {
        this.leftBound = leftBound;
        this.rightBound = rightBound;
        this.jumpForce = -300.0;
        this.jumpInterval = 2.0;
        this.patrolSpeed = 80.0;
        this.gravity = 500.0;
        this.movingRight = true;
        this.jumpTimer = 0.0;
        this.isGrounded = true;
    }

    /**
     * Inicializa o comportamento.
     */
    @Override
    public void onInit() {}

    /**
     * Chamado quando o comportamento é activado.
     */
    @Override
    public void onEnabled() {}

    /**
     * Actualiza o comportamento do inimigo saltador a cada frame.
     * Gere movimento horizontal, gravidade e saltos temporais.
     * @param dt Delta time
     * @param input Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent input) {
        IGameObject self = gameObject();
        ITransform t = self.transform();
        Motion m = self.getMotion();

        if (!isGrounded) {
            m.vy += gravity * dt;

            if (m.vy > 600) {
                m.vy = 600;
            }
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

        jumpTimer += dt;
        if (jumpTimer >= jumpInterval && isGrounded) {
            m.vy = jumpForce;
            isGrounded = false;
            jumpTimer = 0.0;
            System.out.println("Jumping enemy jumped!");
        }

        double dx = m.vx * dt;
        double dy = m.vy * dt;
        t.move(new Ponto(dx, dy), 0);
        self.collider().update();
    }

    /**
     * Gere colisões com outros objectos.
     * Detecta quando o inimigo aterra em plataformas.
     * @param collided Lista de objectos com os quais colidiu
     */
    @Override
    public void onCollision(List<IGameObject> collided) {
        for (IGameObject obj : collided) {
            if (obj.name().startsWith("Platform") || obj.name().startsWith("MovingPlatform")) {
                double enemyBottom = getEnemyBottom();
                double platformTop = getPlatformTop(obj);

                if (enemyBottom >= platformTop &&
                        enemyBottom <= platformTop + groundCheckBuffer &&
                        gameObject().getMotion().vy >= 0) {

                    isGrounded = true;
                    gameObject().getMotion().vy = 0;

                    double adjustment = platformTop - enemyBottom;
                    gameObject().transform().move(new Ponto(0, adjustment), 0);

                    System.out.println("Jumping enemy landed on platform");
                }
            }
        }
    }

    /**
     * Calcula a posição da parte inferior do inimigo.
     * @return Coordenada Y da parte inferior
     */
    private double getEnemyBottom() {
        IGameObject self = gameObject();
        if (self.collider() instanceof Circulo c) {
            return c.centroid().y() + c.getR();
        } else if (self.collider() instanceof Poligono p) {
            return p.getVertices().stream()
                    .mapToDouble(Ponto::y)
                    .max()
                    .orElse(self.transform().position().y());
        }
        return self.transform().position().y();
    }

    /**
     * Calcula a posição do topo da plataforma.
     * @param platform Plataforma a verificar
     * @return Coordenada Y do topo da plataforma
     */
    private double getPlatformTop(IGameObject platform) {
        if (platform.collider() instanceof Circulo c) {
            return c.centroid().y() - c.getR();
        } else if (platform.collider() instanceof Poligono p) {
            return p.getVertices().stream()
                    .mapToDouble(Ponto::y)
                    .min()
                    .orElse(platform.transform().position().y());
        }
        return platform.transform().position().y();
    }

    /**
     * Chamado quando o comportamento é destruído.
     */
    @Override
    public void onDestroy() {}

    /**
     * Verifica se o inimigo está no chão.
     * @return true se estiver no chão
     */
    public boolean isGrounded() {
        return isGrounded;
    }

    /**
     * Obtém o temporizador de salto actual.
     * @return Tempo até ao próximo salto
     */
    public double getJumpTimer() {
        return jumpTimer;
    }

    /**
     * Obtém o intervalo entre saltos.
     * @return Intervalo entre saltos em segundos
     */
    public double getJumpInterval() {
        return jumpInterval;
    }

    /**
     * Verifica se o inimigo está a mover-se para a direita.
     * @return true se estiver a mover-se para a direita
     */
    public boolean isMovingRight() {
        return movingRight;
    }
}