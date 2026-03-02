import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Painel de renderização do jogo com carregamento optimizado de sprites
 * e renderização eficiente usando buffer duplo.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class GamePanel extends JPanel
{
    private final GameEngine engine;
    private Image background;

    /** Buffer para renderização fora do ecrã */
    private BufferedImage offscreenBuffer;

    /** Rectângulo de visualização */
    private Rectangle viewRect = new Rectangle();

    /** Cache de sprites carregados */
    private static final Map<String, Image> sprites = new ConcurrentHashMap<>();

    static {
        ExecutorService executor = Executors.newFixedThreadPool(
                Math.min(4, Runtime.getRuntime().availableProcessors())
        );

        final String[][] spriteData = {
                {"PLAYER_RIGHT", "resources/player.png"},
                {"PLAYER_LEFT", "resources/player_flipp.png"},
                {"ENEMY", "resources/enemy.png"},
                {"COIN", "resources/coin.png"},
                {"CHECKPOINT", "resources/checkpoint.png"},
                {"PLATFORM", "resources/platform.png"},
                {"MOVING_PLATFORM", "resources/platform.png"},
                {"VICTORY_PLATFORM", "resources/victory_platform.png"},
                {"POWERUP_DOUBLEJUMP", "resources/powerup_doublejump.png"},
                {"POWERUP_EXTRALIFE", "resources/powerup_extralife.png"},
                {"POWERUP_SPEED", "resources/powerup_speed.png"},
                {"PROJECTILE", "resources/projectile.png"},
                {"ENEMY_PROJECTILE", "resources/enemy_projectile.png"}
        };

        for (String[] data : spriteData) {
            final String key = data[0];
            final String path = data[1];

            executor.submit(() -> {
                try {
                    File file = new File(path);
                    if (!file.exists()) {
                        System.err.println("Image file not found: " + path);
                        Image placeholder = createPlaceholderImage(64, 64, key);
                        sprites.put(key, placeholder);
                        return;
                    }

                    BufferedImage img = ImageIO.read(file);

                    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                    GraphicsDevice gs = ge.getDefaultScreenDevice();
                    GraphicsConfiguration gc = gs.getDefaultConfiguration();

                    BufferedImage optimizedImg = gc.createCompatibleImage(
                            img.getWidth(), img.getHeight(), Transparency.TRANSLUCENT);

                    Graphics2D g = optimizedImg.createGraphics();
                    g.drawImage(img, 0, 0, null);
                    g.dispose();

                    sprites.put(key, optimizedImg);
                    System.out.println("Loaded optimized sprite: " + key);
                } catch (IOException e) {
                    System.err.println("Error loading image: " + path);
                    e.printStackTrace();

                    Image placeholder = createPlaceholderImage(64, 64, key);
                    sprites.put(key, placeholder);
                }
            });
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                System.err.println("Some sprite loading tasks did not complete in time");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * Cria uma imagem placeholder quando o sprite real não pode ser carregado.
     * @param width Largura da imagem
     * @param height Altura da imagem
     * @param text Texto a mostrar na imagem
     * @return Imagem placeholder criada
     */
    private static Image createPlaceholderImage(int width, int height, String text) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        if (text.startsWith("POWERUP")) {
            if (text.contains("DOUBLEJUMP")) {
                g2.setColor(new Color(0, 255, 255));
            } else if (text.contains("EXTRALIFE")) {
                g2.setColor(new Color(255, 105, 180));
            } else if (text.contains("SPEED")) {
                g2.setColor(new Color(0, 191, 255));
            } else {
                g2.setColor(new Color(200, 200, 255));
            }
        } else {
            switch (text) {
                case "COIN": g2.setColor(Color.YELLOW); break;
                case "CHECKPOINT": g2.setColor(Color.MAGENTA); break;
                case "PROJECTILE": g2.setColor(new Color(255, 69, 0)); break;
                case "ENEMY_PROJECTILE": g2.setColor(new Color(220, 20, 60)); break;
                default: g2.setColor(Color.GRAY);
            }
        }
        g2.fillRect(0, 0, width, height);

        g2.setColor(Color.BLACK);
        g2.drawRect(0, 0, width-1, height-1);

        String displayText = text;
        if (text.length() > 12) {
            if (text.startsWith("POWERUP_")) {
                displayText = "P_" + text.substring(8, Math.min(text.length(), 14));
            } else {
                displayText = text.substring(0, 12);
            }
        }

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(displayText);
        g2.drawString(displayText, (width - textWidth) / 2, height / 2);

        g2.dispose();
        return img;
    }

    /**
     * Cria um novo painel de jogo.
     * @param engine Motor do jogo a renderizar
     */
    public GamePanel(GameEngine engine)
    {
        this.engine = engine;
        setDoubleBuffered(true);
        setOpaque(true);

        loadBackground();
    }

    /**
     * Carrega a imagem de fundo do jogo.
     */
    private void loadBackground() {
        try {
            File bgFile = new File("resources/background.png");
            if (bgFile.exists()) {
                BufferedImage loadedImg = ImageIO.read(bgFile);

                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                GraphicsDevice gs = ge.getDefaultScreenDevice();
                GraphicsConfiguration gc = gs.getDefaultConfiguration();

                background = gc.createCompatibleImage(
                        loadedImg.getWidth(), loadedImg.getHeight(), Transparency.OPAQUE);

                Graphics2D g = ((BufferedImage)background).createGraphics();
                g.drawImage(loadedImg, 0, 0, null);
                g.dispose();
            } else {
                System.err.println("Background image not found: resources/background.png");
            }
        }
        catch (IOException e) {
            System.err.println("Error loading background image");
        }
    }

    /**
     * Renderiza o jogo usando buffer duplo para performance optimizada.
     * @param g Contexto gráfico fornecido pelo Swing
     */
    @Override
    protected void paintComponent(Graphics g)
    {
        int width = getWidth();
        int height = getHeight();

        if (offscreenBuffer == null || offscreenBuffer.getWidth() != width ||
                offscreenBuffer.getHeight() != height) {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice gs = ge.getDefaultScreenDevice();
            GraphicsConfiguration gc = gs.getDefaultConfiguration();

            offscreenBuffer = gc.createCompatibleImage(width, height, Transparency.OPAQUE);
        }

        Graphics2D g2 = offscreenBuffer.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_DITHERING, RenderingHints.VALUE_DITHER_DISABLE);

        if (background != null) {
            g2.drawImage(background, 0, 0, width, height, null);
        } else {
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(0, 0, width, height);
        }

        viewRect.setBounds(0, 0, width, height);

        java.util.List<IGameObject> sortedObjects = new java.util.ArrayList<>(engine.getEnabled());
        sortedObjects.sort((a, b) -> a.transform().layer() - b.transform().layer());

        for (IGameObject go : sortedObjects) {
            ICollider col = go.collider();

            if (col == null || !isObjectVisible(go, col)) continue;

            String objectType = go.name();

            if (col instanceof Poligono poly) {
                renderPolygonObject(g2, go, poly, objectType);
            }
            else if (col instanceof Circulo circle) {
                renderCircleObject(g2, go, circle, objectType);
            }
        }

        g2.dispose();

        g.drawImage(offscreenBuffer, 0, 0, null);
    }

    /**
     * Renderiza objectos com colisor poligonal.
     * @param g2 Contexto gráfico
     * @param go Objecto do jogo
     * @param poly Colisor poligonal
     * @param objectType Tipo do objecto
     */
    private void renderPolygonObject(Graphics2D g2, IGameObject go, Poligono poly, String objectType) {
        if (objectType.startsWith("Platform")) {
            drawGameObject(g2, poly, "PLATFORM", new Color(70, 160, 70));
        }
        else if ("Player".equals(objectType)) {
            boolean facingLeft = false;
            if (go.behaviour() instanceof PlayerControllerBehaviour pcb) {
                facingLeft = pcb.isFacingLeft();
            }

            String spriteKey = facingLeft ? "PLAYER_LEFT" : "PLAYER_RIGHT";
            drawGameObject(g2, poly, spriteKey, Color.BLUE);
        }
        else if (objectType.contains("Enemy")) {
            drawGameObject(g2, poly, "ENEMY", Color.RED);
        }
        else if ("VictoryPlatform".equals(objectType)) {
            drawGameObject(g2, poly, "VICTORY_PLATFORM", Color.YELLOW);
        }
        else if (objectType.startsWith("Checkpoint")) {
            drawGameObject(g2, poly, "CHECKPOINT", Color.MAGENTA);
        }
        else if (objectType.startsWith("MovingPlatform")) {
            drawGameObject(g2, poly, "MOVING_PLATFORM", Color.GRAY);
        }
    }

    /**
     * Renderiza objectos com colisor circular.
     * @param g2 Contexto gráfico
     * @param go Objecto do jogo
     * @param circle Colisor circular
     * @param objectType Tipo do objecto
     */
    private void renderCircleObject(Graphics2D g2, IGameObject go, Circulo circle, String objectType) {
        if (objectType.startsWith("Coin")) {
            drawCircleObject(g2, circle, "COIN", Color.ORANGE);
        }
        else if (objectType.startsWith("Powerup")) {
            String powerupType = "";
            if (objectType.contains("_")) {
                powerupType = objectType.substring(objectType.indexOf("_") + 1);
            }

            String spriteKey = "POWERUP_" + powerupType.toUpperCase();
            drawCircleObject(g2, circle, spriteKey, Color.CYAN);
        }
        else if (objectType.startsWith("Projectile") || objectType.startsWith("EnemyProjectile")) {
            String spriteKey = objectType.startsWith("EnemyProjectile") ? "ENEMY_PROJECTILE" : "PROJECTILE";
            drawCircleObject(g2, circle, spriteKey, new Color(255, 69, 0));
        }
    }

    /**
     * Verifica se um objecto está visível dentro do rectângulo de visualização.
     * @param obj Objecto a verificar
     * @param col Colisor do objecto
     * @return true se o objecto estiver visível
     */
    private boolean isObjectVisible(IGameObject obj, ICollider col) {
        Rectangle objRect = null;

        if (col instanceof Circulo c) {
            int radius = (int) Math.ceil(c.getR());
            int x = (int) (c.centroid().x() - radius);
            int y = (int) (c.centroid().y() - radius);
            int size = radius * 2;
            objRect = new Rectangle(x, y, size, size);
        }
        else if (col instanceof Poligono p) {
            double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
            double maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;

            for (Ponto v : p.getVertices()) {
                minX = Math.min(minX, v.x());
                minY = Math.min(minY, v.y());
                maxX = Math.max(maxX, v.x());
                maxY = Math.max(maxY, v.y());
            }

            int x = (int) Math.floor(minX);
            int y = (int) Math.floor(minY);
            int width = (int) Math.ceil(maxX - minX);
            int height = (int) Math.ceil(maxY - minY);

            objRect = new Rectangle(x, y, width, height);
        }

        if (objRect == null) {
            return true;
        }

        Rectangle expandedView = new Rectangle(
                viewRect.x - 50,
                viewRect.y - 50,
                viewRect.width + 100,
                viewRect.height + 100
        );

        return expandedView.intersects(objRect);
    }

    /**
     * Desenha um objecto do jogo usando sprite ou cor de fallback.
     * @param g2 Contexto gráfico
     * @param poly Colisor poligonal
     * @param spriteKey Chave para o sprite no cache
     * @param fallbackColor Cor a usar se o sprite não estiver disponível
     */
    private void drawGameObject(Graphics2D g2, Poligono poly, String spriteKey, Color fallbackColor) {
        List<Ponto> vertices = poly.getVertices();
        if (vertices.size() < 3) return;

        Ponto v0 = vertices.get(0);
        Ponto v2 = vertices.get(2);

        int x = (int) Math.round(Math.min(v0.x(), v2.x()));
        int y = (int) Math.round(Math.min(v0.y(), v2.y()));
        int w = (int) Math.round(Math.abs(v2.x() - v0.x()));
        int h = (int) Math.round(Math.abs(v2.y() - v0.y()));

        Image sprite = (spriteKey != null) ? sprites.get(spriteKey) : null;

        if (sprite != null) {
            g2.drawImage(sprite, x, y, w, h, null);
        } else {
            g2.setColor(fallbackColor);
            g2.fillRect(x, y, w, h);
        }
    }

    /**
     * Desenha um objecto circular usando sprite ou cor de fallback.
     * @param g2 Contexto gráfico
     * @param circle Colisor circular
     * @param spriteKey Chave para o sprite no cache
     * @param fallbackColor Cor a usar se o sprite não estiver disponível
     */
    private void drawCircleObject(Graphics2D g2, Circulo circle, String spriteKey, Color fallbackColor) {
        double radius = circle.getR();
        ITransform transform = circle.transform;

        int x = (int) Math.round(transform.position().x() - radius);
        int y = (int) Math.round(transform.position().y() - radius);
        int diameter = (int) Math.round(radius * 2);

        Image sprite = (spriteKey != null) ? sprites.get(spriteKey) : null;

        if (sprite != null) {
            g2.drawImage(sprite, x, y, diameter, diameter, null);
        } else {
            g2.setColor(fallbackColor);
            g2.fillOval(x, y, diameter, diameter);
        }
    }
}