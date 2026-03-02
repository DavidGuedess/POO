/**
 * Classe abstrata que representa uma figura geométrica.
 * Define os métodos básicos que todas as figuras geométricas devem implementar.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public abstract class FiguraGeometrica
{
    /**
     * Calcula o perímetro da figura.
     * @return Perímetro da figura em unidades de comprimento
     */
    public abstract double perimetro();

    /**
     * Calcula a área da figura.
     * @return Área da figura em unidades quadradas
     */
    public abstract double area();
}