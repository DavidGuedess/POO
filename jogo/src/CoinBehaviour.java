/**
 * Comportamento para moedas colectáveis do jogo.
 * As moedas rodam e flutuam até serem recolhidas pelo jogador.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class CoinBehaviour extends Behaviour {
    private static final double ROTATION_SPEED = 90.0; // graus por segundo
    private static final double HOVER_AMPLITUDE = 5.0; // amplitude do movimento vertical
    private static final double HOVER_FREQUENCY = 2.0; // frequência do movimento vertical

    private double initialY;
    private double hoverTime = 0;
    private boolean collected = false;

    /**
     * Inicializa o comportamento da moeda.
     * Guarda a posição Y inicial para o efeito de flutuação.
     */
    @Override
    public void onInit() {
        initialY = gameObject().transform().position().y();
    }

    /**
     * Actualiza o comportamento da moeda a cada frame.
     * Aplica rotação e movimento de flutuação vertical.
     * @param dt Delta time
     * @param ie Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie) {
        if (collected) return;

        gameObject().transform().rotate(ROTATION_SPEED * dt);

        hoverTime += dt;
        double offsetY = Math.sin(hoverTime * Math.PI * 2 * HOVER_FREQUENCY) * HOVER_AMPLITUDE;

        gameObject().transform().move(
                new Ponto(0, initialY - gameObject().transform().position().y() + offsetY),
                0
        );

        gameObject().collider().update();
    }

    /**
     * Gere colisões com outros objectos.
     * Quando o jogador toca na moeda, ela é recolhida e removida do jogo.
     * @param others Lista de objectos que colidiram com a moeda
     */
    @Override
    public void onCollision(java.util.List<IGameObject> others) {
        if (collected) return;

        for (IGameObject other : others) {
            if ("Player".equals(other.name())) {
                collected = true;

                gameObject().transform().move(
                        new Ponto(10000, 10000),
                        0
                );

                System.out.println("Coin collected by player!");
                break;
            }
        }
    }
}