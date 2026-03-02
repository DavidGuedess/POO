import java.util.List;

/**
 * Comportamento base para inimigos que patrulham entre dois pontos.
 * Move-se horizontalmente entre limites esquerdo e direito.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class EnemyBehaviour extends Behaviour
{
    private final double leftBound, rightBound;
    private boolean movingRight;
    private final double speed = 100.0;

    /**
     * Cria um novo comportamento de inimigo patrulheiro.
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     */
    public EnemyBehaviour(double leftBound, double rightBound)
    {
        this.leftBound  = leftBound;
        this.rightBound = rightBound;
        this.movingRight = true;
    }

    /**
     * Inicializa o comportamento.
     * Implementação vazia.
     */
    @Override
    public void onInit()
    {
    }

    /**
     * Chamado quando o comportamento é activado.
     * Implementação vazia.
     */
    @Override
    public void onEnabled()
    {

    }

    /**
     * Actualiza o movimento do inimigo a cada frame.
     * Move o inimigo entre os limites definidos, mudando direcção
     * quando atinge um dos extremos.
     * @param dt Delta time
     * @param input Eventos de input (não utilizado)
     */
    @Override
    public void onUpdate(double dt, IInputEvent input)
    {
        IGameObject self = gameObject();
        ITransform t = self.transform();
        Motion m = self.getMotion();

        if (movingRight)
        {
            m.vx = speed;
            if (t.position().x() >= rightBound)
            {
                movingRight = false;
            }
        }
        else
        {
            m.vx = -speed;

            if (t.position().x() <= leftBound)
            {
                movingRight = true;
            }
        }

        double dx = m.vx * dt;
        double dy = m.vy * dt;
        t.move(new Ponto(dx, dy), 0);

        self.collider().update();
    }

    /**
     * Gere colisões com outros objectos.
     * Implementação vazia.
     * @param collided Lista de objectos com os quais colidiu
     */
    @Override
    public void onCollision(List<IGameObject> collided)
    {
    }

    /**
     * Chamado quando o comportamento é destruído.
     * Implementação vazia.
     */
    @Override
    public void onDestroy()
    {
    }
}