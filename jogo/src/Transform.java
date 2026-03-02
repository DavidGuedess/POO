/**
 * Implementa transformações geométricas (translação, rotação, escala).
 * Mantém o estado da posição, camada, ângulo e escala de um objecto.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class Transform implements ITransform {
    private Ponto position;
    private int layer;
    private double angle;
    private double scaleFactor;

    /**
     * Constrói uma transformação com valores iniciais.
     * @param x Coordenada x inicial
     * @param y Coordenada y inicial
     * @param layer Camada inicial (ordem de renderização)
     * @param angle Ângulo inicial em graus
     * @param scale Escala inicial (1.0 = tamanho normal)
     */
    public Transform(double x, double y, int layer, double angle, double scale) {
        this.position = new Ponto(x, y);
        this.layer = layer;
        this.angle = angle % 360;
        if (this.angle < 0) this.angle += 360;
        this.scaleFactor = scale;
    }

    /**
     * Move o objecto alterando sua posição e camada.
     * @param dPos Vetor de movimento (deslocamento em x e y)
     * @param dlayer Alteração de camada (pode ser positiva ou negativa)
     */
    @Override
    public void move(Ponto dPos, int dlayer) {
        this.position.move(dPos.x(), dPos.y());
        this.layer += dlayer;
    }

    /**
     * Roda o objecto somando um ângulo à rotação actual.
     * O ângulo é normalizado para o intervalo [0, 360).
     * @param dTheta Ângulo a adicionar (em graus)
     */
    @Override
    public void rotate(double dTheta) {
        this.angle = (this.angle + dTheta) % 360;
        if (this.angle < 0) this.angle += 360;
    }

    /**
     * Altera a escala do objecto somando um factor.
     * @param dScale Factor a adicionar à escala actual
     */
    @Override
    public void scale(double dScale) {
        this.scaleFactor += dScale;
    }

    /**
     * Obtém a posição actual do objecto.
     * @return Ponto representando a posição actual
     */
    @Override
    public Ponto position() {
        return position;
    }

    /**
     * Obtém a camada actual do objecto.
     * Camadas com valores menores são renderizadas primeiro.
     * @return Camada actual
     */
    @Override
    public int layer() {
        return layer;
    }

    /**
     * Obtém o ângulo actual do objecto.
     * @return Ângulo actual em graus, no intervalo [0, 360)
     */
    @Override
    public double angle() {
        return angle;
    }

    /**
     * Obtém a escala actual do objecto.
     * @return Escala actual (1.0 = tamanho normal)
     */
    @Override
    public double scale() {
        return scaleFactor;
    }
}