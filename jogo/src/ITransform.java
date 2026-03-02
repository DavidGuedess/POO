/**
 * Interface para objectos que podem ser transformados (mover, rodar, escalar).
 * Define as operações básicas de transformação geométrica.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public interface ITransform
{
    /**
     * Move o objecto por um vector de deslocamento.
     * @param dPos Vector de movimento (delta x, delta y)
     * @param dlayer Delta da camada (alteração na profundidade)
     */
    void move(Ponto dPos, int dlayer);

    /**
     * Roda o objecto por um ângulo especificado.
     * @param dTheta Ângulo de rotação em graus (positivo = anti-horário)
     */
    void rotate(double dTheta);

    /**
     * Escala o objecto por um factor especificado.
     * @param dScale Factor de escala a adicionar (positivo = aumenta, negativo = diminui)
     */
    void scale(double dScale);

    /**
     * Obtém a posição actual do objecto.
     * @return Ponto representando a posição actual
     */
    Ponto position();

    /**
     * Obtém a camada actual do objecto.
     * Camadas controlam a ordem de renderização.
     * @return Camada actual
     */
    int layer();

    /**
     * Obtém o ângulo actual do objecto.
     * @return Ângulo actual em graus
     */
    double angle();

    /**
     * Obtém a escala actual do objecto.
     * @return Escala actual (1.0 = tamanho normal)
     */
    double scale();
}