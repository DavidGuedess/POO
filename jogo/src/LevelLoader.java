import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Carrega níveis do jogo a partir de ficheiros de texto e cria os objectos correspondentes.
 * Suporta diferentes tipos de objectos incluindo plataformas, inimigos, moedas e powerups.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class LevelLoader {
    private GameEngine engine;
    private final int screenWidth;
    private final int screenHeight;

    /** Mapa de objectos criados no nível actual */
    private final Map<String, IGameObject> levelObjects = new HashMap<>();

    private double playerSpawnX;
    private double playerSpawnY;

    /**
     * Cria um novo carregador de níveis para o motor e dimensões especificados.
     * @param engine Motor do jogo a popular com objectos
     * @param screenWidth Largura do ecrã
     * @param screenHeight Altura do ecrã
     */
    public LevelLoader(GameEngine engine, int screenWidth, int screenHeight) {
        this.engine = engine;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    /**
     * Carrega um nível a partir de um ficheiro e cria todos os objectos necessários.
     * @param levelFile Caminho para o ficheiro do nível
     * @return O objecto jogador criado
     * @throws IOException Se houver erro na leitura do ficheiro
     */
    public IGameObject loadLevel(String levelFile) throws IOException {
        engine.destroyAll();
        levelObjects.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(levelFile))) {
            String line;

            // Primeira linha: posição inicial do jogador
            line = reader.readLine();
            String[] playerPos = line.split(",");
            playerSpawnX = Double.parseDouble(playerPos[0]);
            playerSpawnY = Double.parseDouble(playerPos[1]);

            IGameObject player = createPlayer(playerSpawnX, playerSpawnY);

            // Processa cada linha do ficheiro
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue; // Pula linhas vazias e comentários
                }

                processLevelObject(line);
            }

            System.out.println("Level loaded successfully!");
            return player;
        }
    }

    /**
     * Processa uma única linha do ficheiro de nível e cria o objecto apropriado.
     * @param line Linha do ficheiro de nível
     */
    private void processLevelObject(String line) {
        String[] parts = line.split(":");
        String type = parts[0].trim();
        String[] params = parts[1].trim().split(",");

        switch (type) {
            case "Platform":
                createPlatform(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // largura
                        Double.parseDouble(params[3])  // altura
                );
                break;

            case "Enemy":
                createEnemy(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // limite esquerdo
                        Double.parseDouble(params[3])  // limite direito
                );
                break;

            case "PatrolEnemy":
                createPatrolEnemy(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // limite esquerdo
                        Double.parseDouble(params[3])  // limite direito
                );
                break;

            case "ChasingEnemy":
                createChasingEnemy(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // limite esquerdo
                        Double.parseDouble(params[3]), // limite direito
                        Double.parseDouble(params[4])  // alcance de detecção
                );
                break;

            case "JumpingEnemy":
                createJumpingEnemy(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // limite esquerdo
                        Double.parseDouble(params[3])  // limite direito
                );
                break;

            case "ShootingEnemy":
                createShootingEnemy(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // limite esquerdo
                        Double.parseDouble(params[3]), // limite direito
                        Double.parseDouble(params[4])  // alcance de tiro
                );
                break;

            case "Coin":
                createCoin(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1])  // y
                );
                break;

            case "Checkpoint":
                createCheckpoint(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1])  // y
                );
                break;

            case "Powerup":
                createPowerup(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        params[2]                      // tipo de powerup
                );
                break;

            case "MovingPlatform":
                createMovingPlatform(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // largura
                        Double.parseDouble(params[3]), // altura
                        Double.parseDouble(params[4]), // x inicial
                        Double.parseDouble(params[5]), // y inicial
                        Double.parseDouble(params[6]), // x final
                        Double.parseDouble(params[7]), // y final
                        Double.parseDouble(params[8])  // velocidade
                );
                break;

            case "VictoryPlatform":
                createVictoryPlatform(
                        Double.parseDouble(params[0]), // x
                        Double.parseDouble(params[1]), // y
                        Double.parseDouble(params[2]), // largura
                        Double.parseDouble(params[3])  // altura
                );
                break;

            default:
                System.out.println("Unknown object type: " + type);
                break;
        }
    }

    /**
     * Cria o objecto jogador.
     * @param x Coordenada X de spawn do jogador
     * @param y Coordenada Y de spawn do jogador
     * @return O objecto jogador criado
     */
    private IGameObject createPlayer(double x, double y) {
        double pw = 40;
        double ph = 60;
        Transform tp = new Transform(x, y, 0, 0, 1);

        List<Ponto> playerRect = List.of(
                new Ponto(-pw/2, -ph/2),
                new Ponto(-pw/2,  ph/2),
                new Ponto( pw/2,  ph/2),
                new Ponto( pw/2, -ph/2)
        );

        Poligono pcoll = new Poligono(tp, playerRect);
        PlayerControllerBehaviour pcb = new PlayerControllerBehaviour(screenWidth, screenHeight, x, y);

        GameObject player = new GameObject(
                "Player", tp, pcoll,
                new Motion(0, 0, 0, 0, 0),
                pcb
        );
        engine.add(player);
        levelObjects.put("Player", player);
        return player;
    }

    /**
     * Cria uma plataforma padrão.
     * @param x Coordenada X do centro da plataforma
     * @param y Coordenada Y do centro da plataforma
     * @param width Largura da plataforma
     * @param height Altura da plataforma
     */
    private void createPlatform(double x, double y, double width, double height) {
        Transform tPlat = new Transform(x, y, 0, 0, 1);

        List<Ponto> verts = List.of(
                new Ponto(-width/2, -height/2),
                new Ponto(-width/2,  height/2),
                new Ponto( width/2,  height/2),
                new Ponto( width/2, -height/2)
        );

        Poligono platCol = new Poligono(tPlat, verts);
        GameObject platform = new GameObject(
                "Platform_" + levelObjects.size(), tPlat, platCol,
                new Motion(0, 0, 0, 0, 0),
                new PlatformBehaviour()
        );
        engine.add(platform);
        levelObjects.put("Platform_" + levelObjects.size(), platform);
    }

    /**
     * Cria um inimigo básico de patrulha (compatibilidade).
     * @param x Coordenada X inicial do inimigo
     * @param y Coordenada Y inicial do inimigo
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     */
    private void createEnemy(double x, double y, double leftBound, double rightBound) {
        createPatrolEnemy(x, y, leftBound, rightBound);
    }

    /**
     * Cria um inimigo de patrulha.
     * @param x Coordenada X inicial do inimigo
     * @param y Coordenada Y inicial do inimigo
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     */
    private void createPatrolEnemy(double x, double y, double leftBound, double rightBound) {
        Transform te = new Transform(x, y, 0, 0, 1);

        List<Ponto> ev = List.of(
                new Ponto(-20, -30),
                new Ponto(-20, 30),
                new Ponto( 20, 30),
                new Ponto( 20, -30)
        );

        Poligono ec = new Poligono(te, ev);
        EnemyBehaviour eb = new EnemyBehaviour(leftBound, rightBound);

        GameObject enemy = new GameObject(
                "PatrolEnemy_" + levelObjects.size(), te, ec,
                new Motion(0, 0, 0, 0, 0),
                eb
        );
        engine.add(enemy);
        levelObjects.put("PatrolEnemy_" + levelObjects.size(), enemy);
    }

    /**
     * Cria um inimigo perseguidor.
     * @param x Coordenada X inicial do inimigo
     * @param y Coordenada Y inicial do inimigo
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     * @param detectionRange Alcance em que o inimigo começa a perseguir o jogador
     */
    private void createChasingEnemy(double x, double y, double leftBound, double rightBound, double detectionRange) {
        Transform te = new Transform(x, y, 0, 0, 1);

        List<Ponto> ev = List.of(
                new Ponto(-20, -30),
                new Ponto(-20, 30),
                new Ponto( 20, 30),
                new Ponto( 20, -30)
        );

        Poligono ec = new Poligono(te, ev);
        ChasingEnemyBehaviour eb = new ChasingEnemyBehaviour(leftBound, rightBound, detectionRange);

        GameObject enemy = new GameObject(
                "ChasingEnemy_" + levelObjects.size(), te, ec,
                new Motion(0, 0, 0, 0, 0),
                eb
        );
        engine.add(enemy);
        levelObjects.put("ChasingEnemy_" + levelObjects.size(), enemy);
    }

    /**
     * Cria um inimigo saltador.
     * @param x Coordenada X inicial do inimigo
     * @param y Coordenada Y inicial do inimigo
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     */
    private void createJumpingEnemy(double x, double y, double leftBound, double rightBound) {
        Transform te = new Transform(x, y, 0, 0, 1);

        List<Ponto> ev = List.of(
                new Ponto(-20, -30),
                new Ponto(-20, 30),
                new Ponto( 20, 30),
                new Ponto( 20, -30)
        );

        Poligono ec = new Poligono(te, ev);
        JumpingEnemyBehaviour eb = new JumpingEnemyBehaviour(leftBound, rightBound);

        GameObject enemy = new GameObject(
                "JumpingEnemy_" + levelObjects.size(), te, ec,
                new Motion(0, 0, 0, 0, 0),
                eb
        );
        engine.add(enemy);
        levelObjects.put("JumpingEnemy_" + levelObjects.size(), enemy);
    }

    /**
     * Cria um inimigo atirador.
     * @param x Coordenada X inicial do inimigo
     * @param y Coordenada Y inicial do inimigo
     * @param leftBound Limite esquerdo da patrulha
     * @param rightBound Limite direito da patrulha
     * @param shootRange Alcance em que o inimigo dispara contra o jogador
     */
    private void createShootingEnemy(double x, double y, double leftBound, double rightBound, double shootRange) {
        Transform te = new Transform(x, y, 0, 0, 1);

        List<Ponto> ev = List.of(
                new Ponto(-20, -30),
                new Ponto(-20, 30),
                new Ponto( 20, 30),
                new Ponto( 20, -30)
        );

        Poligono ec = new Poligono(te, ev);
        ShootingEnemyBehaviour eb = new ShootingEnemyBehaviour(leftBound, rightBound, shootRange, engine);

        GameObject enemy = new GameObject(
                "ShootingEnemy_" + levelObjects.size(), te, ec,
                new Motion(0, 0, 0, 0, 0),
                eb
        );
        engine.add(enemy);
        levelObjects.put("ShootingEnemy_" + levelObjects.size(), enemy);
    }

    /**
     * Cria uma moeda coleccionável.
     * @param x Coordenada X da moeda
     * @param y Coordenada Y da moeda
     */
    private void createCoin(double x, double y) {
        double coinRadius = 15;
        Transform tCoin = new Transform(x, y, 0, 0, 1);
        Circulo coinCollider = new Circulo(tCoin, coinRadius);

        GameObject coin = new GameObject(
                "Coin_" + levelObjects.size(), tCoin, coinCollider,
                new Motion(0, 0, 0, 0, 0),
                new CoinBehaviour()
        );
        engine.add(coin);
        levelObjects.put("Coin_" + levelObjects.size(), coin);
    }

    /**
     * Cria um checkpoint.
     * @param x Coordenada X do checkpoint
     * @param y Coordenada Y do checkpoint
     */
    private void createCheckpoint(double x, double y) {
        double width = 30;
        double height = 60;
        Transform tCheckpoint = new Transform(x, y, 0, 0, 1);

        List<Ponto> verts = List.of(
                new Ponto(-width/2, -height/2),
                new Ponto(-width/2,  height/2),
                new Ponto( width/2,  height/2),
                new Ponto( width/2, -height/2)
        );

        Poligono checkpointCollider = new Poligono(tCheckpoint, verts);

        GameObject checkpoint = new GameObject(
                "Checkpoint_" + levelObjects.size(), tCheckpoint, checkpointCollider,
                new Motion(0, 0, 0, 0, 0),
                new CheckpointBehaviour()
        );
        engine.add(checkpoint);
        levelObjects.put("Checkpoint_" + levelObjects.size(), checkpoint);
    }

    /**
     * Cria um powerup.
     * @param x Coordenada X do powerup
     * @param y Coordenada Y do powerup
     * @param type Tipo de powerup (ex: "DoubleJump", "ExtraLife")
     */
    private void createPowerup(double x, double y, String type) {
        GameObject powerup = PowerupFactory.createPowerup(type, x, y, 20.0);
        engine.add(powerup);
        levelObjects.put("Powerup_" + type + "_" + levelObjects.size(), powerup);
        System.out.println("Created powerup: " + powerup.name() + " at (" + x + ", " + y + ")");
    }

    /**
     * Cria uma plataforma móvel.
     * @param x Coordenada X inicial do centro da plataforma
     * @param y Coordenada Y inicial do centro da plataforma
     * @param width Largura da plataforma
     * @param height Altura da plataforma
     * @param startX Posição X inicial do movimento
     * @param startY Posição Y inicial do movimento
     * @param endX Posição X final do movimento
     * @param endY Posição Y final do movimento
     * @param speed Velocidade de movimento
     */
    private void createMovingPlatform(double x, double y, double width, double height,
                                      double startX, double startY, double endX, double endY,
                                      double speed) {
        Transform tPlat = new Transform(x, y, 0, 0, 1);

        List<Ponto> verts = List.of(
                new Ponto(-width/2, -height/2),
                new Ponto(-width/2,  height/2),
                new Ponto( width/2,  height/2),
                new Ponto( width/2, -height/2)
        );

        Poligono platCol = new Poligono(tPlat, verts);

        Ponto startPoint = new Ponto(startX, startY);
        Ponto endPoint = new Ponto(endX, endY);

        MovingPlatformBehaviour behaviour = new MovingPlatformBehaviour(startPoint, endPoint, speed);

        GameObject platform = new GameObject(
                "MovingPlatform_" + levelObjects.size(), tPlat, platCol,
                new Motion(0, 0, 0, 0, 0),
                behaviour
        );
        engine.add(platform);
        levelObjects.put("MovingPlatform_" + levelObjects.size(), platform);
    }

    /**
     * Cria a plataforma de vitória que completa o nível quando tocada.
     * @param x Coordenada X da plataforma de vitória
     * @param y Coordenada Y da plataforma de vitória
     * @param width Largura da plataforma de vitória
     * @param height Altura da plataforma de vitória
     */
    private void createVictoryPlatform(double x, double y, double width, double height) {
        Transform tv = new Transform(x, y, 0, 0, 1);

        List<Ponto> verts = List.of(
                new Ponto(-width/2, -height/2),
                new Ponto(-width/2,  height/2),
                new Ponto( width/2,  height/2),
                new Ponto( width/2, -height/2)
        );

        Poligono vcoll = new Poligono(tv, verts);

        GameObject victoryPlatform = new GameObject(
                "VictoryPlatform", tv, vcoll,
                new Motion(0, 0, 0, 0, 0),
                new PlatformBehaviour()
        );
        engine.add(victoryPlatform);
        levelObjects.put("VictoryPlatform", victoryPlatform);
    }
}