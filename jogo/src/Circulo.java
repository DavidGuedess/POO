import java.util.List;

/**
 * Representa um círculo geométrico com um ponto central e raio.
 * Implementa detecção de colisões com outras formas geométricas.
 * @author PL4 grupo 5
 * @version 25/05/2025
 * @inv O raio deve ser positivo (raio > 0)
 */
public class Circulo extends Collider
{
    private double raio;
    private double baseR;

    /**
     * Constrói um círculo com centro e raio especificados.
     * @param transform Transform do GameObject
     * @param r Raio do círculo (deve ser positivo)
     */
    public Circulo(ITransform t, double r) {
        super(t);
        this.baseR = this.raio = r;
        validar();
        applyTransform();
    }

    /**
     * Constrói um círculo a partir de uma string com coordenadas e raio.
     * @param transform Transform do GameObject
     * @param parametros String no formato "x y raio"
     */
    public Circulo(ITransform transform, String parametros)
    {
        super(transform);
        String[] partes = parametros.split(" ");

        double x = Double.parseDouble(partes[0]);
        double y = Double.parseDouble(partes[1]);
        double raio = Double.parseDouble(partes[2]);

        this.raio = raio;
        validar();
        applyTransform();
    }

    /**
     * Valida se o raio do círculo é positivo.
     * @throws IllegalArgumentException Se o raio for inválido
     */
    private void validar()
    {
        if (raio <= 0)
        {
            throw new IllegalArgumentException("Circulo:vi");
        }
    }

    /**
     * Obtém o raio do círculo.
     * @return Valor do raio
     */
    public double getR()
    {
        return raio;
    }

    /**
     * Calcula o perímetro do círculo.
     * @return Perímetro do círculo (2 * π * raio)
     */
    @Override
    public double perimetro()
    {
        return 2 * Math.PI * raio;
    }

    /**
     * Calcula a área do círculo.
     * @return Área do círculo (π * raio²)
     */
    @Override
    public double area()
    {
        return Math.PI * Math.pow(raio, 2);
    }

    /**
     * Testa a existência de colisão com outro círculo.
     * Dois círculos colidem se a distância entre centros for menor
     * ou igual à soma dos seus raios.
     * @param c Círculo a testar
     * @return true se houver colisão, false caso contrário
     */
    @Override
    protected boolean collideWith(Circulo c) {
        double distance = centroid().distance(c.centroid());
        return distance <= getR() + c.getR();
    }

    /**
     * Testa a existência de colisão com um polígono.
     * Verifica se alguma aresta do polígono intersecta o círculo.
     * @param p Polígono a testar
     * @return true se houver colisão, false caso contrário
     */
    @Override
    protected boolean collideWith(Poligono p) {
        List<Ponto> vertices = p.vertices;
        for (int i = 0; i < vertices.size(); i++) {
            Reta edge = new Reta(vertices.get(i), vertices.get((i+1) % vertices.size()));
            if (edge.intersecta(this))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * Aplica a transformação do objecto ao círculo.
     * Actualiza o raio baseado na escala da transformação.
     */
    private void applyTransform() {
        double scale = transform.scale();
        raio = baseR * scale;
    }

    /**
     * Actualiza o círculo aplicando a transformação actual.
     * Deve ser chamado após alterações na transformação.
     */
    public void update() {
        applyTransform();
    }

    /**
     * Retorna a representação do círculo no formato "(x,y) raio".
     * @return String formatada com as coordenadas e raio
     */
    @Override
    public String toString()
    {
        return String.format("%s %.2f", transform.position(), raio);
    }
}