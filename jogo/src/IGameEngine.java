/**
 * Interface que define os métodos obrigatórios para motores de jogo.
 * Define a gestão de objectos activos e inactivos, bem como
 * processamento de input e detecção de colisões.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public interface IGameEngine
{
    /**
     * Adiciona um objecto à lista de objectos activos.
     * @param go Objecto a adicionar
     */
    void addEnabled(IGameObject go);

    /**
     * Adiciona um objecto à lista de objectos inactivos.
     * @param go Objecto a adicionar
     */
    void addDisabled(IGameObject go);

    /**
     * Activa um objecto inactivo.
     * @param go Objecto a activar
     */
    void enable(IGameObject go);

    /**
     * Desactiva um objecto activo.
     * @param go Objecto a desactivar
     */
    void disable(IGameObject go);

    /**
     * Verifica se um objecto está activo.
     * @param go Objecto a verificar
     * @return true se o objecto estiver activo
     */
    boolean isEnabled(IGameObject go);

    /**
     * Verifica se um objecto está inactivo.
     * @param go Objecto a verificar
     * @return true se o objecto estiver inactivo
     */
    boolean isDisabled(IGameObject go);

    /**
     * Obtém a lista de objectos activos.
     * @return Lista imutável de objectos activos
     */
    java.util.List<IGameObject> getEnabled();

    /**
     * Obtém a lista de objectos inactivos.
     * @return Lista imutável de objectos inactivos
     */
    java.util.List<IGameObject> getDisabled();

    /**
     * Destrói um objecto, removendo-o do motor.
     * @param go Objecto a destruir
     */
    void destroy(IGameObject go);

    /**
     * Destrói todos os objectos do motor.
     */
    void destroyAll();

    /**
     * Executa o ciclo principal do motor.
     */
    void run();

    /**
     * Recebe e processa um evento de input.
     * @param ie Evento de input recebido
     */
    void receiveInput(IInputEvent ie);

    /**
     * Verifica colisões entre todos os objectos activos.
     * @return Lista de strings descrevendo as colisões detectadas
     */
    java.util.List<String> checkCollisions();
}