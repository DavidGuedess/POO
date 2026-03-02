/**
 * Interface que define os métodos obrigatórios para objectos do jogo.
 * Todos os elementos interactivos do jogo devem implementar esta interface.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public interface IGameObject
{
    /**
     * Obtém o nome do objecto.
     * O nome deve ser único para facilitar identificação e depuração.
     * @return Nome do objecto
     */
    String name();

    /**
     * Obtém a transformação do objecto.
     * A transformação contém posição, rotação, escala e camada.
     * @return Transformação do objecto
     */
    ITransform transform();

    /**
     * Obtém o comportamento do objecto.
     * O comportamento define como o objecto reage a eventos e actualizações.
     * @return Comportamento do objecto
     */
    IBehaviour behaviour();

    /**
     * Obtém o colisor do objecto.
     * O colisor é usado para detecção de colisões com outros objectos.
     * @return Colisor do objecto
     */
    ICollider collider();

    /**
     * Obtém os dados de movimento do objecto.
     * Inclui velocidades linear e angular, bem como alterações de escala e camada.
     * @return Dados de movimento
     */
    Motion getMotion();
}