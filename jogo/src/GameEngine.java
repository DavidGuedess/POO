import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.awt.Rectangle;

/**
 * Motor de jogo optimizado com particionamento espacial para detecção de colisões.
 * Gere todos os objectos do jogo, suas actualizações e interacções.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class GameEngine implements IGameEngine
{
    private final List<IGameObject> enabled = new ArrayList<>();
    private IInputEvent lastInput;
    private static final double DT = 1.0 / 60.0; // Delta time fixo a 60 FPS

    /** Tamanho de cada célula da grelha espacial */
    private static final int CELL_SIZE = 100;
    private Map<GridCoord, List<IGameObject>> spatialGrid = new HashMap<>();

    private final int screenWidth;
    private final int screenHeight;

    /**
     * Construtor com dimensões do ecrã especificadas.
     * @param screenWidth Largura do ecrã em píxeis
     * @param screenHeight Altura do ecrã em píxeis
     */
    public GameEngine(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    /**
     * Construtor com dimensões padrão do ecrã.
     */
    public GameEngine() {
        this(800, 600); // Tamanho padrão
    }

    /**
     * Adiciona um objecto à lista de objectos activos.
     * O objecto é inicializado e activado automaticamente.
     * @param go Objecto a adicionar
     */
    @Override
    public void addEnabled(IGameObject go)
    {
        enabled.add(go);
        go.behaviour().gameObject(go);
        go.behaviour().onInit();
        go.behaviour().onEnabled();
    }

    /**
     * Método auxiliar para adicionar objectos (compatibilidade).
     * @param go Objecto a adicionar
     */
    public void add(IGameObject go)
    {
        addEnabled(go);
    }

    /**
     * Adiciona um objecto à lista de objectos inactivos.
     * Implementação vazia - não suportado nesta versão.
     * @param go Objecto a adicionar
     */
    @Override
    public void addDisabled(IGameObject go)
    {
    }

    /**
     * Activa um objecto inactivo.
     * Implementação vazia - não suportado nesta versão.
     * @param go Objecto a activar
     */
    @Override
    public void enable(IGameObject go)
    {
    }

    /**
     * Desactiva um objecto activo.
     * Implementação vazia - não suportado nesta versão.
     * @param go Objecto a desactivar
     */
    @Override
    public void disable(IGameObject go)
    {
    }

    /**
     * Verifica se um objecto está activo.
     * @param go Objecto a verificar
     * @return true se o objecto estiver na lista de activos
     */
    @Override
    public boolean isEnabled(IGameObject go)
    {
        return enabled.contains(go);
    }

    /**
     * Verifica se um objecto está inactivo.
     * @param go Objecto a verificar
     * @return false (não há lista de inactivos nesta versão)
     */
    @Override
    public boolean isDisabled(IGameObject go)
    {
        return false;
    }

    /**
     * Obtém a lista de objectos activos.
     * @return Lista imutável de objectos activos
     */
    @Override
    public List<IGameObject> getEnabled()
    {
        return Collections.unmodifiableList(enabled);
    }

    /**
     * Obtém a lista de objectos inactivos.
     * @return Lista vazia (não há objectos inactivos nesta versão)
     */
    @Override
    public List<IGameObject> getDisabled()
    {
        return Collections.emptyList();
    }

    /**
     * Remove um objecto do motor, destruindo-o.
     * @param go Objecto a destruir
     */
    @Override
    public void destroy(IGameObject go)
    {
        enabled.remove(go);
    }

    /**
     * Remove todos os objectos do motor.
     */
    @Override
    public void destroyAll()
    {
        enabled.clear();
    }

    /**
     * Executa o ciclo principal do motor.
     * Implementação vazia - use simulateFrame() directamente.
     */
    @Override
    public void run()
    {
    }

    /**
     * Recebe e armazena um evento de input para processamento.
     * @param ie Evento de input recebido
     */
    public void receiveInput(IInputEvent ie)
    {
        this.lastInput = ie;
    }

    /**
     * Simula um único frame de lógica do jogo.
     * Actualiza todos os objectos e detecta colisões.
     */
    public void simulateFrame() {
        for (IGameObject go : new ArrayList<>(enabled))
        {
            go.behaviour().onUpdate(DT, lastInput);
        }
        lastInput = null;

        detectCollisions();
    }

    /**
     * Simula múltiplos frames consecutivos.
     * @param frames Número de frames a simular
     */
    public void simulateFrames(int frames)
    {
        for (int i = 0; i < frames; i++) simulateFrame();
    }

    /**
     * Detecção de colisões optimizada usando particionamento espacial.
     * Divide o espaço em células para reduzir o número de testes necessários.
     */
    private void detectCollisions()
    {
        spatialGrid.clear();

        for (IGameObject go : new ArrayList<>(enabled))
        {
            if (go.collider() == null) continue;

            Rectangle bounds = getObjectBounds(go);

            int startX = Math.max(0, bounds.x / CELL_SIZE);
            int startY = Math.max(0, bounds.y / CELL_SIZE);
            int endX = Math.max(0, (bounds.x + bounds.width) / CELL_SIZE);
            int endY = Math.max(0, (bounds.y + bounds.height) / CELL_SIZE);

            for (int x = startX; x <= endX; x++)
            {
                for (int y = startY; y <= endY; y++)
                {
                    GridCoord coord = new GridCoord(x, y);
                    spatialGrid.computeIfAbsent(coord, k -> new ArrayList<>()).add(go);
                }
            }
        }

        for (IGameObject a : new ArrayList<>(enabled))
        {
            if (a.collider() == null) continue;

            List<IGameObject> possibleCollisions = new ArrayList<>();
            Rectangle boundsA = getObjectBounds(a);

            int startX = Math.max(0, boundsA.x / CELL_SIZE);
            int startY = Math.max(0, boundsA.y / CELL_SIZE);
            int endX = Math.max(0, (boundsA.x + boundsA.width) / CELL_SIZE);
            int endY = Math.max(0, (boundsA.y + boundsA.height) / CELL_SIZE);

            for (int x = startX; x <= endX; x++) {
                for (int y = startY; y <= endY; y++) {
                    GridCoord coord = new GridCoord(x, y);
                    List<IGameObject> cellObjects = spatialGrid.get(coord);

                    if (cellObjects != null) {
                        for (IGameObject b : cellObjects) {
                            if (a == b) continue;
                            if (possibleCollisions.contains(b)) continue;
                            if (a.transform().layer() != b.transform().layer()) continue;

                            possibleCollisions.add(b);
                        }
                    }
                }
            }

            List<IGameObject> actualCollisions = new ArrayList<>();
            for (IGameObject b : possibleCollisions) {
                if (b.collider() != null && a.collider().collidesWith(b.collider())) {
                    actualCollisions.add(b);
                }
            }

            if (!actualCollisions.isEmpty()) {
                a.behaviour().onCollision(actualCollisions);
            }
        }
    }

    /**
     * Calcula os limites rectangulares de um objecto para particionamento espacial.
     * @param obj Objecto a analisar
     * @return Rectângulo delimitador do objecto
     */
    private Rectangle getObjectBounds(IGameObject obj) {
        ICollider col = obj.collider();

        if (col instanceof Circulo c) {
            double radius = c.getR();
            int x = (int)(c.centroid().x() - radius);
            int y = (int)(c.centroid().y() - radius);
            int size = (int)(radius * 2);
            return new Rectangle(x, y, size, size);
        }
        else if (col instanceof Poligono p) {
            List<Ponto> vertices = p.getVertices();
            if (vertices.isEmpty()) {
                return new Rectangle(0, 0, 0, 0);
            }

            double minX = Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;
            double maxX = Double.MIN_VALUE;
            double maxY = Double.MIN_VALUE;

            for (Ponto v : vertices) {
                minX = Math.min(minX, v.x());
                minY = Math.min(minY, v.y());
                maxX = Math.max(maxX, v.x());
                maxY = Math.max(maxY, v.y());
            }

            return new Rectangle(
                    (int)minX,
                    (int)minY,
                    (int)(maxX - minX),
                    (int)(maxY - minY)
            );
        }

        return new Rectangle(
                (int)obj.transform().position().x() - 10,
                (int)obj.transform().position().y() - 10,
                20, 20
        );
    }

    /**
     * Verifica colisões entre todos os objectos (método legado).
     * @return Lista vazia (funcionalidade movida para detectCollisions)
     */
    @Override
    public List<String> checkCollisions()
    {
        return Collections.emptyList();
    }

    /**
     * Classe para coordenadas da grelha espacial.
     * Usada como chave no mapa de particionamento espacial.
     */
    private static class GridCoord {
        final int x, y;

        /**
         * Cria uma nova coordenada da grelha.
         * @param x Coordenada x da célula
         * @param y Coordenada y da célula
         */
        GridCoord(int x, int y) {
            this.x = x;
            this.y = y;
        }

        /**
         * Verifica igualdade com outra coordenada.
         * @param o Objecto a comparar
         * @return true se as coordenadas forem iguais
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            GridCoord gridCoord = (GridCoord) o;
            return x == gridCoord.x && y == gridCoord.y;
        }

        /**
         * Calcula o hash code da coordenada.
         * @return Hash code baseado nas coordenadas x e y
         */
        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }
}