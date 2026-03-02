/**
 * Representa um segmento de reta entre dois pontos no plano 2D.
 * Implementa operações geométricas como teste de colinearidade e interseção.
 * @author PL4 grupo 5
 * @version 25/05/2025
 * @inv Os pontos p1 e p2 não podem ser coincidentes
 */
class Reta
{
    private Ponto p1, p2;

    /**
     * Constrói um segmento de reta entre dois pontos.
     * @param p1 Primeiro ponto do segmento
     * @param p2 Segundo ponto do segmento
     * @throws IllegalArgumentException Se os pontos forem iguais
     */
    public Reta(Ponto p1, Ponto p2)
    {
        this.p1 = p1;
        this.p2 = p2;
        if (!validar())
        {
            throw new IllegalArgumentException("Segmento:vi");
        }
    }

    /**
     * Obtém o primeiro ponto do segmento.
     * @return Ponto p1
     */
    public Ponto getP1() { return p1; }

    /**
     * Obtém o segundo ponto do segmento.
     * @return Ponto p2
     */
    public Ponto getP2() { return p2; }

    /**
     * Valida se o segmento é válido (pontos diferentes).
     * Dois pontos são considerados iguais se a distância entre eles
     * for menor que um epsilon muito pequeno.
     * @return true se válido, false caso contrário
     */
    private boolean validar()
    {
        return !(Math.abs(p1.x() - p2.x()) < 1e-9 && Math.abs(p1.y() - p2.y()) < 1e-9);
    }

    /**
     * Verifica se um ponto é colinear com o segmento de reta.
     * Usa o determinante para verificar se três pontos estão alinhados.
     * @param outro Ponto a verificar
     * @return true se colinear, false caso contrário
     */
    public boolean colinear(Ponto outro)
    {
        double determinante = p1.x()*(p2.y()-outro.y()) + p2.x()*(outro.y()-p1.y()) + outro.x()*(p1.y()-p2.y());
        return Math.abs(determinante) < 1e-9;
    }

    /**
     * Verifica se este segmento intersecta outro segmento.
     * Usa o método paramétrico para encontrar intersecções.
     * @param r Outro segmento de reta
     * @return true se houver interseção, false caso contrário
     */
    public boolean intersecta(Reta r) {
        Ponto A = this.p1, B = this.p2;
        Ponto C = r.p1, D = r.p2;

        // Calcula o determinante para verificar se as retas são paralelas
        double det = (B.x() - A.x()) * (D.y() - C.y()) - (B.y() - A.y()) * (D.x() - C.x());
        if (Math.abs(det) < 1e-9) return false;

        // Calcula os parâmetros t e u da interseção
        double t = ((C.x() - A.x()) * (D.y() - C.y()) - (C.y() - A.y()) * (D.x() - C.x())) / det;
        double u = ((C.x() - A.x()) * (B.y() - A.y()) - (C.y() - A.y()) * (B.x() - A.x())) / det;

        // Verifica se a interseção ocorre dentro dos segmentos
        return (t > 0 && t < 1 && u > 0 && u < 1);
    }

    /**
     * Verifica se este segmento intersecta um círculo.
     * Usa a fórmula quadrática para encontrar pontos de interseção.
     * @param C Círculo a verificar
     * @return true se houver interseção, false caso contrário
     */
    public boolean intersecta(Circulo C)
    {
        double cx = C.centroid().x(), cy = C.centroid().y();
        double raio = C.getR();

        // Vetor direção do segmento
        double dx = p2.x() - p1.x();
        double dy = p2.y() - p1.y();

        // Coeficientes da equação quadrática
        double a = dx * dx + dy * dy;
        double b = 2 * (dx * (p1.x() - cx) + dy * (p1.y() - cy));
        double c = (p1.x() - cx) * (p1.x() - cx) + (p1.y() - cy) * (p1.y() - cy) - raio * raio;

        // Calcula o discriminante
        double discriminante = b * b - 4 * a * c;
        if (discriminante < 0) return false;

        // Calcula os pontos de interseção
        double t1 = (-b - Math.sqrt(discriminante)) / (2 * a);
        double t2 = (-b + Math.sqrt(discriminante)) / (2 * a);

        // Verifica se algum ponto de interseção está no segmento
        return (t1 > 0 && t1 < 1) || (t2 > 0 && t2 < 1);
    }
}