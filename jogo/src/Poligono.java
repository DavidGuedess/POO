import java.util.ArrayList;
import java.util.List;

/**
 * Representa um polígono geométrico definido por vértices.
 * Implementa cálculo de área, perímetro e detecção de colisões.
 * @author PL4 grupo 5
 * @version 25/05/2025
 * @inv Deve ter pelo menos 3 vértices, sem arestas que se intersectam e sem 3 pontos colineares consecutivos
 */
public class Poligono extends Collider
{
    protected List<Ponto> vertices;

    /**
     * Constrói um polígono a partir de uma lista de vértices.
     * @param transform Referência ITransform do GameObject
     * @param v Lista de vértices que definem o polígono
     * @throws IllegalArgumentException Se os vértices forem inválidos
     */
    public Poligono(ITransform transform, List<Ponto> v)
    {
        super(transform);
        validar(v);
        this.vertices = v;
        transformVertices();
    }

    /**
     * Constrói um polígono a partir de uma string com coordenadas.
     * @param transform Referência ITransform do GameObject
     * @param parametros String no formato "x1 y1 x2 y2 ... xn yn"
     * @throws IllegalArgumentException Se as coordenadas forem inválidas
     */
    public Poligono(ITransform transform, String parametros)
    {
        this(transform, parsePontos(parametros));
    }

    /**
     * Converte uma string de coordenadas numa lista de pontos.
     * @param s String contendo pares de coordenadas separados por espaços
     * @return Lista de pontos criada
     * @throws NumberFormatException Se as coordenadas não forem números válidos
     */
    private static List<Ponto> parsePontos(String s)
    {
        String[] partes = s.split(" ");
        List<Ponto> pontos = new ArrayList<>();
        for (int i = 0; i < partes.length - 1; i+=2) {
            double x = Double.parseDouble(partes[i]);
            double y = Double.parseDouble(partes[i + 1]);
            pontos.add(new Ponto(x, y));
        }
        return pontos;
    }

    /**
     * Valida as propriedades do polígono.
     * @param vertices Lista de vértices a validar
     * @throws IllegalArgumentException Se o polígono for inválido
     */
    private void validar(List<Ponto> vertices)
    {
        if (vertices.size() < 3)
        {
            throw new IllegalArgumentException("Poligono:vi");
        }
        validarArestasNaoInterceptam(vertices);
        validarTresPontosNaoColineares(vertices);
    }

    /**
     * Valida que nenhuma aresta intersecta outra.
     * @param vertices Lista de vértices a validar
     * @throws IllegalArgumentException Se houver arestas que se intersectam
     */
    private void validarArestasNaoInterceptam(List<Ponto> vertices) {
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            Reta aresta1 = new Reta(vertices.get(i), vertices.get((i + 1) % n));
            for (int j = i + 2; j < n; j++) {
                // Pula a verificação entre a primeira e a última aresta, que compartilham vértice
                if (i == 0 && j == n - 1) {
                    continue;
                }
                Reta aresta2 = new Reta(vertices.get(j), vertices.get((j + 1) % n));
                if (aresta1.intersecta(aresta2)) {
                    throw new IllegalArgumentException("Poligono:vi");
                }
            }
        }
    }

    /**
     * Valida que não há 3 vértices consecutivos colineares.
     * @param vertices Lista de vértices a validar
     * @throws IllegalArgumentException Se houver 3 pontos colineares
     */
    private void validarTresPontosNaoColineares(List<Ponto> vertices)
    {
        for (int i = 0; i < vertices.size(); i++)
        {
            Reta aresta = new Reta(vertices.get(i), vertices.get((i + 1) % vertices.size()));
            Ponto proximo = vertices.get((i + 2) % vertices.size());
            if (aresta.colinear(proximo))
            {
                throw new IllegalArgumentException("Poligono:vi");
            }
        }
    }

    /**
     * Calcula o perímetro do polígono.
     * Soma as distâncias entre vértices consecutivos.
     * @return Perímetro do polígono
     */
    @Override
    public double perimetro()
    {
        double perimetro = 0;
        for (int i = 0; i < vertices.size(); i++)
        {
            Ponto actual = vertices.get(i);
            Ponto proximo = vertices.get((i + 1) % vertices.size());
            perimetro += actual.distance(proximo);
        }
        return perimetro;
    }

    /**
     * Calcula a área do polígono usando o método do determinante.
     * @return Área do polígono (valor sempre positivo)
     */
    @Override
    public double area()
    {
        return Math.abs(signedArea());
    }

    /**
     * Calcula a área com sinal do polígono (importante para o cálculo do centroide).
     * @return Área com sinal do polígono
     */
    private double signedArea(){
        double area = 0;
        for (int i = 0; i < vertices.size(); i++)
        {
            Ponto actual = vertices.get(i);
            Ponto proximo = vertices.get((i + 1) % vertices.size());
            area += actual.x()*proximo.y() - proximo.x()*actual.y();
        }
        return area/2;
    }

    /**
     * Verifica colisões com um círculo.
     * Testa se alguma aresta do polígono intersecta o círculo.
     * @param c Círculo a testar
     * @return true se houver colisão, false caso contrário
     */
    @Override
    protected boolean collideWith(Circulo c) {
        for (int i = 0; i < vertices.size(); i++) {
            Reta edge = new Reta(vertices.get(i), vertices.get((i+1) % vertices.size()));
            if (edge.intersecta(c)) return true;
        }
        return false;
    }

    /**
     * Verifica colisões com outro polígono.
     * Testa se alguma aresta deste polígono intersecta alguma aresta do outro.
     * @param p Polígono a testar
     * @return true se houver colisão, false caso contrário
     */
    @Override
    protected boolean collideWith(Poligono p) {
        List<Ponto> otherVertices = p.vertices;
        for (int i = 0; i < vertices.size(); i++) {
            Reta edgeA = new Reta(vertices.get(i), vertices.get((i+1) % vertices.size()));
            for (int j = 0; j < otherVertices.size(); j++) {
                Reta edgeB = new Reta(otherVertices.get(j), otherVertices.get((j+1) % otherVertices.size()));
                if (edgeA.intersecta(edgeB))
                {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Calcula e cria o centroide do polígono dados os vértices originais.
     * @return Centroide do colisor do tipo polígono
     */
    private Ponto compute_centroid(){
        return new Ponto(centroid_x(), centroid_y());
    }

    /**
     * Calcula a coordenada x do centroide usando a fórmula padrão.
     * @return Coordenada x do centroide
     */
    private double centroid_x()
    {
        double c_x = 0;
        double area = signedArea();
        int n = vertices.size();

        for (int i = 0; i < n; i++)
        {
            Ponto actual = vertices.get(i);
            Ponto proximo = vertices.get((i + 1) % n);
            c_x += (actual.x() + proximo.x())*(actual.x()*proximo.y() - proximo.x()*actual.y());
        }
        return c_x/(6*area);
    }

    /**
     * Calcula a coordenada y do centroide usando a fórmula padrão.
     * @return Coordenada y do centroide
     */
    private double centroid_y()
    {
        double c_y = 0;
        double area = signedArea();
        int n = vertices.size();

        for (int i = 0; i < n; i++)
        {
            Ponto actual = vertices.get(i);
            Ponto proximo = vertices.get((i + 1) % n);
            c_y += (actual.y() + proximo.y())*(actual.x()*proximo.y() - proximo.x()*actual.y());
        }
        return c_y/(6*area);
    }

    /**
     * Calcula as posições dos vértices de acordo com a Transform do GameObject.
     * Aplica escala, rotação e translação aos vértices originais.
     */
    private void transformVertices() {
        double scale = transform.scale();
        double angle = transform.angle();

        Ponto centroid = compute_centroid();
        double dx = transform.position().x() - centroid.x();
        double dy = transform.position().y() - centroid.y();

        for (Ponto p : vertices) {
            p.scale(scale, centroid);
            p.rotate(angle, centroid);
            p.move(dx, dy);
        }
    }

    /**
     * Actualiza o polígono aplicando as transformações actuais.
     * Deve ser chamado após alterações na transformação.
     */
    public void update()
    {
        transformVertices();
    }

    /**
     * Obtém uma lista imutável dos vértices do polígono.
     * @return Lista imutável de vértices
     */
    public List<Ponto> getVertices() {
        return java.util.Collections.unmodifiableList(vertices);
    }

    /**
     * Retorna representação textual do polígono.
     * @return String com os vértices no formato "(x1,y1) (x2,y2) ... (xn,yn)"
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Ponto v : vertices) {
            sb.append(String.format("%s ", v));
        }
        return sb.toString().trim();
    }
}