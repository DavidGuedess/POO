/**
 * Comportamento para objectos checkpoint do jogo.
 * Os checkpoints são activados quando o jogador os toca,
 * servindo como pontos de renascimento.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class CheckpointBehaviour extends Behaviour {
    private boolean activated = false;
    private double animationTime = 0;

    /**
     * Actualiza o comportamento do checkpoint a cada frame.
     * Quando activado, mostra uma animação piscante.
     * @param dt Delta time
     * @param ie Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie) {
        if (activated) {
            animationTime += dt;

            if (animationTime % 2 < 0.1) {
                System.out.println("Checkpoint active!");
            }
        }
    }

    /**
     * Gere colisões com outros objectos.
     * Activa o checkpoint quando o jogador o toca.
     * @param others Lista de objectos que colidiram com o checkpoint
     */
    @Override
    public void onCollision(java.util.List<IGameObject> others) {
        if (activated) return;

        for (IGameObject other : others) {
            if ("Player".equals(other.name())) {
                activated = true;
                animationTime = 0;
                System.out.println("Checkpoint activated!");
                break;
            }
        }
    }

    /**
     * Verifica se o checkpoint está activado.
     * @return true se o checkpoint foi activado pelo jogador
     */
    public boolean isActivated() {
        return activated;
    }
}