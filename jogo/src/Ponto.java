/**
 * Representa um ponto em 2D com coordenadas x e y.
 * Oferece operações básicas como movimento, rotação e escala.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
class Ponto
{
    private double x;
    private double y;

    /**
     * Constrói um ponto com as coordenadas especificadas.
     * @param x Coordenada x do ponto
     * @param y Coordenada y do ponto
     */
    Ponto(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    /**
     * Obtém a coordenada x do ponto.
     * @return Valor da coordenada x
     */
    double x(){
        return this.x;
    }

    /**
     * Obtém a coordenada y do ponto.
     * @return Valor da coordenada y
     */
    double y(){
        return this.y;
    }

    /**
     * Move o ponto conforme os deltas especificados.
     * @param dx Deslocamento em x
     * @param dy Deslocamento em y
     */
    public void move(double dx, double dy)
    {
        this.x += dx;
        this.y += dy;
    }

    /**
     * Roda o ponto em torno de um pivot por um ângulo especificado.
     * @param angleDegrees Ângulo de rotação em graus
     * @param pivot Ponto de rotação (centro da rotação)
     * @see Math#toRadians(double)
     */
    public void rotate(double angleDegrees, Ponto pivot)
    {
        double radians = Math.toRadians(angleDegrees);
        double sin = Math.sin(radians), cos = Math.cos(radians);

        // Calcula posição relativa ao pivot
        double relX = x - pivot.x;
        double relY = y - pivot.y;

        // Aplica rotação e reposiciona relativamente ao pivot
        this.x = relX * cos - relY * sin + pivot.x;
        this.y = relX * sin + relY * cos + pivot.y;
    }

    /**
     * Escala o ponto em relação a um pivot por um factor especificado.
     * @param factor Factor de escala (1.0 = sem alteração, 2.0 = duplica, 0.5 = metade)
     * @param pivot Ponto de referência para a escala
     */
    public void scale(double factor, Ponto pivot)
    {
        this.x = (x - pivot.x) * factor + pivot.x;
        this.y = (y - pivot.y) * factor + pivot.y;
    }

    /**
     * Calcula a distância euclidiana para outro ponto.
     * @param p Ponto de destino
     * @return Distância entre os dois pontos
     * @see Math#sqrt(double)
     */
    double distance(Ponto p)
    {
        return Math.sqrt(Math.pow(p.x - x, 2) + Math.pow(p.y - y, 2));
    }

    /**
     * Retorna representação textual do ponto.
     * @return String no formato "(x,y)" com duas casas decimais
     */
    @Override
    public String toString() {
        return String.format("(%.2f,%.2f)", x, y);
    }
}