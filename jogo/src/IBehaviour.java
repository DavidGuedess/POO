/**
 * Interface que define os métodos obrigatórios para comportamentos de objectos do jogo.
 * Todos os comportamentos devem implementar esta interface para definir
 * como reagem a eventos do ciclo de vida e interacções.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public interface IBehaviour
{
    /**
     * Obtém o objecto do jogo associado a este comportamento.
     * @return O objecto do jogo
     */
    IGameObject gameObject();

    /**
     * Define o objecto do jogo associado a este comportamento.
     * @param go O objecto do jogo a associar
     */
    void gameObject(IGameObject go);

    /**
     * Chamado quando o comportamento é inicializado.
     * Usado para configuração inicial.
     */
    void onInit();

    /**
     * Chamado quando o comportamento é activado.
     * Usado quando o objecto volta a ficar activo.
     */
    void onEnabled();

    /**
     * Chamado quando o comportamento é desactivado.
     * Usado quando o objecto fica inactivo temporariamente.
     */
    void onDisabled();

    /**
     * Chamado quando o comportamento é destruído.
     * Usado para limpeza de recursos.
     */
    void onDestroy();

    /**
     * Chamado a cada frame para actualizar o comportamento.
     * @param dt Delta time (tempo decorrido desde a última actualização)
     * @param ie Evento de input recebido neste frame
     */
    void onUpdate(double dt, IInputEvent ie);

    /**
     * Chamado quando o objecto colide com outros objectos.
     * @param others Lista de objectos com os quais colidiu
     */
    void onCollision(java.util.List<IGameObject> others);
}