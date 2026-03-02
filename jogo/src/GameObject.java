import java.util.ArrayList;
import java.util.List;

/**
 * Representa um objecto do jogo com nome, transformação, colisor, movimento e comportamento.
 * Esta é a classe fundamental que representa todos os elementos interactivos do jogo.
 * @author PL4 grupo 5
 * @version 25/05/2025
 * @inv O nome não pode ser nulo
 */
public class GameObject implements IGameObject
{
    private String name;
    private ITransform transform;
    private ICollider collider;
    private Motion motion;
    private IBehaviour behaviour;

    /**
     * Constrói um GameObject completo com comportamento.
     * @param name Nome do objecto (deve ser único e não nulo)
     * @param transform Transformação do objecto (posição, rotação, escala)
     * @param collider Colisor para detecção de colisões
     * @param motion Dados de movimento (velocidades e deltas)
     * @param behaviour Comportamento que define as acções do objecto
     */
    public GameObject(String name, ITransform transform, ICollider collider, Motion motion, IBehaviour behaviour)
    {
        this.name = name;
        this.transform = transform;
        this.collider = collider;
        this.motion = motion;
        this.behaviour = behaviour;
        this.behaviour.gameObject(this);
        this.behaviour.onInit();
    }

    /**
     * Constrói um GameObject básico sem comportamento específico.
     * @param name Nome do objecto
     * @param transform Transformação do objecto
     * @param collider Colisor do objecto
     * @param motion Dados de movimento
     */
    public GameObject(String name, ITransform transform, ICollider collider, Motion motion)
    {
        this.name = name;
        this.transform = transform;
        this.collider = collider;
        this.motion = motion;
    }

    /**
     * Obtém o comportamento associado ao objecto.
     * @return Comportamento do objecto
     */
    @Override
    public IBehaviour behaviour()
    {
        return behaviour;
    }

    /**
     * Obtém o nome do objecto.
     * @return Nome do objecto
     */
    @Override
    public String name()
    {
        return name;
    }

    /**
     * Obtém a transformação do objecto.
     * @return Transformação do objecto (posição, rotação, escala)
     */
    @Override
    public ITransform transform()
    {
        return transform;
    }

    /**
     * Obtém o colisor do objecto.
     * @return Colisor usado para detecção de colisões
     */
    @Override
    public ICollider collider()
    {
        return collider;
    }

    /**
     * Obtém os dados de movimento do objecto.
     * @return Objecto Motion com velocidades e deltas
     */
    public Motion getMotion()
    {
        return motion;
    }

    /**
     * Define um novo nome para o objecto.
     * @param s Novo nome do objecto
     */
    public void setName(String s) {
        this.name = s;
    }

    /**
     * Retorna a representação textual completa do objecto.
     * Inclui nome, dados de transformação e informações do colisor.
     * @return String formatada com todas as informações do objecto
     */
    @Override
    public String toString()
    {
        String t = String.format(
                "(%.2f,%.2f) %d %.2f %.2f",
                transform.position().x(),
                transform.position().y(),
                transform.layer(),
                transform.angle(),
                transform.scale()
        );
        return name + "\n" + t + "\n" + collider.toString();
    }
}