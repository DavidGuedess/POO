/**
 * Interface que define os métodos obrigatórios para colisores de objectos do jogo.
 * Todos os colisores devem implementar esta interface para participar
 * no sistema de detecção de colisões.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public interface ICollider
{
    /**
     * Obtém o centroide do colisor.
     * O centroide é o ponto central geométrico da forma.
     * @return Ponto representando o centroide do colisor
     */
    Ponto centroid();

    /**
     * Representação textual do colisor.
     * @return String que descreve o colisor
     */
    String toString();

    /**
     * Verifica a existência de colisão com outro colisor.
     * @param other Colisor com o qual se testa a colisão
     * @return true se houver colisão, false caso contrário
     */
    boolean collidesWith(ICollider other);

    /**
     * Actualiza o estado do colisor.
     * Deve ser chamado após alterações na transformação do objecto.
     */
    void update();
}