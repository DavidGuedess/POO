/**
 * Comportamento melhorado para plataformas estáticas com tratamento adequado de colisões.
 * Plataformas são objectos estáticos que servem de superfície para outros objectos.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class PlatformBehaviour extends Behaviour {

    /**
     * Inicializa o comportamento da plataforma.
     * Implementação vazia pois plataformas são estáticas.
     */
    @Override
    public void onInit() {
    }

    /**
     * Actualiza o comportamento da plataforma.
     * Implementação vazia pois plataformas não se movem.
     * @param dt Delta time
     * @param ie Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie) {
    }

    /**
     * Gere colisões com outros objectos.
     * Implementação vazia - as plataformas apenas servem de superfície.
     * @param others Lista de objectos que colidiram com a plataforma
     */
    @Override
    public void onCollision(java.util.List<IGameObject> others) {
        for (IGameObject other : others) {
            // Plataformas são estáticas, não reagem a colisões
        }
    }
}