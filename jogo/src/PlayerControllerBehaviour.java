import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Comportamento do controlador do jogador com interacções melhoradas de plataforma
 * e detecção de chão. Corrige o bug onde o jogador não cai ao sair das plataformas.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class PlayerControllerBehaviour extends Behaviour {
    private final double screenWidth, screenHeight;

    private double MOVE_SPEED = 200.0;
    private static final double JUMP_VELOCITY = -400;
    private static final double FAST_FALL_VELOCITY = 600;
    private static final double GRAVITY = 800;

    private static final double COYOTE_TIME = 0.15;
    private static final double JUMP_BUFFER_TIME = 0.1;
    private static final double GROUND_CHECK_TIMEOUT = 0.05;

    private boolean facingLeft = false;

    private double vy = 0;
    private boolean onGround = false;
    private double coyoteTimeCounter = 0;
    private double jumpBufferCounter = 0;
    private boolean isJumping = false;
    private double groundCheckTimer = 0;

    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean jumpPressed = false;
    private boolean leftReleased = true;
    private boolean rightReleased = true;
    private boolean jumpReleased = true;

    private boolean ridingPlatform = false;
    private Ponto platformVelocity = new Ponto(0, 0);
    private boolean platformContactThisFrame = false;

    private KeyEventWrapper lastKeyEvent = null;

    private final double spawnX, spawnY;
    private static final int INITIAL_LIVES = 3;
    private int lives = INITIAL_LIVES;
    private int coins = 0;

    private boolean levelComplete = false;
    private Ponto lastCheckpoint;
    private boolean doubleJumpEnabled = false;
    private boolean hasDoubleJumped = false;

    /**
     * Estados de animação do jogador.
     */
    public enum PlayerState {
        IDLE, RUNNING, JUMPING, FALLING
    }

    private PlayerState currentState = PlayerState.IDLE;

    /** StringBuilder para informações de debug */
    private StringBuilder debugInfo = new StringBuilder();

    /**
     * Cria um novo comportamento de controlador do jogador.
     * @param screenWidth Largura do ecrã
     * @param screenHeight Altura do ecrã
     * @param spawnX Posição X de spawn inicial
     * @param spawnY Posição Y de spawn inicial
     */
    public PlayerControllerBehaviour(double screenWidth, double screenHeight, double spawnX, double spawnY) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.lives = INITIAL_LIVES;
        this.lastCheckpoint = new Ponto(spawnX, spawnY);
    }

    /**
     * Inicializa o comportamento do jogador.
     * Coloca o jogador no último checkpoint conhecido.
     */
    public void onInit() {
        respawnAtCheckpoint();
    }

    /**
     * Actualiza o comportamento do jogador a cada frame.
     * Gere input, física, movimento e colisões.
     * @param dt Delta time
     * @param ie Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie) {
        platformContactThisFrame = false;
        handleInput(ie);

        if (onGround || ridingPlatform) {
            coyoteTimeCounter = COYOTE_TIME;
        } else {
            coyoteTimeCounter -= dt;
        }

        if (jumpBufferCounter > 0) jumpBufferCounter -= dt;

        double vx = 0;
        if (leftPressed && !rightPressed) {
            vx = -MOVE_SPEED;
            facingLeft = true;
        }
        if (rightPressed && !leftPressed) {
            vx = MOVE_SPEED;
            facingLeft = false;
        }

        if (ridingPlatform) {
            go.transform().move(new Ponto(platformVelocity.x() * dt, platformVelocity.y() * dt), 0);
        }

        go.transform().move(new Ponto(vx * dt, 0), 0);
        debugInfo.append("Applying player horizontal move: ").append(vx * dt).append("\n");

        updateJumpingState(dt);

        if (!onGround) {
            vy += GRAVITY * dt;
            if (vy > FAST_FALL_VELOCITY) vy = FAST_FALL_VELOCITY;
        }

        go.transform().move(new Ponto(0, vy * dt), 0);

        go.collider().update();

        if (!platformContactThisFrame) {
            onGround = false;
            ridingPlatform = false;
        }

        if (getPlayerBottom() > screenHeight + 50) {
            lives = Math.max(0, lives - 1);
            System.out.println("Fell out of bounds! Lives left = " + lives);
            SoundFX.play("die.wav");
            if (lives <= 0) {
                System.out.println("Game Over");
            } else {
                respawnAtCheckpoint();
            }
            return;
        }

        jumpPressed = false;
    }

    /**
     * Processa eventos de input do teclado.
     * @param ie Evento de input recebido
     */
    private void handleInput(IInputEvent ie) {
        if (ie instanceof KeyEventWrapper k) {
            lastKeyEvent = k;
            int code = k.event.getKeyCode();

            switch (k.event.getID()) {
                case KeyEvent.KEY_PRESSED:
                    debugInfo.append("Key pressed: ").append(code).append("\n");

                    if ((code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) && leftReleased) {
                        leftPressed = true;
                        leftReleased = false;
                        debugInfo.append("Left pressed\n");
                    }

                    if ((code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) && rightReleased) {
                        rightPressed = true;
                        rightReleased = false;
                        debugInfo.append("Right pressed\n");
                    }

                    if ((code == KeyEvent.VK_SPACE || code == KeyEvent.VK_W || code == KeyEvent.VK_UP) && jumpReleased) {
                        jumpPressed = true;
                        jumpReleased = false;
                        jumpBufferCounter = JUMP_BUFFER_TIME;
                        debugInfo.append("Jump pressed, buffer: ").append(jumpBufferCounter).append("\n");
                    }

                    if ((code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) && !onGround) {
                        vy = FAST_FALL_VELOCITY;
                        debugInfo.append("Fast fall\n");
                    }
                    break;

                case KeyEvent.KEY_RELEASED:
                    debugInfo.append("Key released: ").append(code).append("\n");

                    if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                        leftPressed = false;
                        leftReleased = true;
                        debugInfo.append("Left released\n");
                    }

                    if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                        rightPressed = false;
                        rightReleased = true;
                        debugInfo.append("Right released\n");
                    }

                    if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                        jumpReleased = true;

                        // Salto de altura variável
                        if (vy < 0) {
                            vy *= 0.5;
                            debugInfo.append("Jump released early, cutting velocity\n");
                        }
                    }
                    break;
            }
        }
    }

    /**
     * Actualiza o estado de salto com Coyote Time e Jump Buffering.
     * @param dt Delta time
     */
    private void updateJumpingState(double dt) {
        if (onGround || ridingPlatform) {
            coyoteTimeCounter = COYOTE_TIME;
            debugInfo.append("On ground/platform, reset coyote time\n");
            hasDoubleJumped = false;
        } else {
            coyoteTimeCounter -= dt;
            debugInfo.append("In air, coyote time: ").append(coyoteTimeCounter).append("\n");
        }

        if (jumpBufferCounter > 0) {
            jumpBufferCounter -= dt;
            debugInfo.append("Jump buffer: ").append(jumpBufferCounter).append("\n");
        }

        boolean shouldJump = (jumpPressed || jumpBufferCounter > 0) && (coyoteTimeCounter > 0);
        boolean shouldDoubleJump = (jumpPressed || jumpBufferCounter > 0) && doubleJumpEnabled &&
                !hasDoubleJumped && !onGround && coyoteTimeCounter <= 0;

        if (shouldJump) {
            performJump();
            coyoteTimeCounter = 0;
            jumpBufferCounter = 0;
            debugInfo.append("Performing jump\n");
        } else if (shouldDoubleJump) {
            performDoubleJump();
            jumpBufferCounter = 0;
            debugInfo.append("Performing double jump\n");
        }

        if (vy > 0) {
            isJumping = false;
        }
    }

    /**
     * Executa um salto normal.
     */
    private void performJump() {
        vy = JUMP_VELOCITY;
        onGround = false;
        ridingPlatform = false;
        isJumping = true;
        SoundFX.play("jump.wav");
        System.out.println(SoundFX.class.getClassLoader().getResource("jump.wav"));
        System.out.println("Jump!");
    }

    /**
     * Executa um salto duplo.
     */
    private void performDoubleJump() {
        vy = JUMP_VELOCITY * 0.8;
        hasDoubleJumped = true;
        isJumping = true;
        System.out.println("Double Jump!");
        SoundFX.play("jump.wav");
    }

    /**
     * Gere colisões com outros objectos do jogo.
     * @param others Lista de objectos que colidiram com o jogador
     */
    @Override
    public void onCollision(List<IGameObject> others) {
        boolean foundGroundThisFrame = false;

        for (IGameObject o : others) {
            if (o.name().startsWith("Platform") || o.name().startsWith("MovingPlatform")) {
                boolean wasOnPlatform = handlePlatformCollision(o);
                if (wasOnPlatform) {
                    foundGroundThisFrame = true;
                    platformContactThisFrame = true;
                }
            }
        }

        if (!foundGroundThisFrame && !isJumping) {
            if (groundCheckTimer <= 0) {
                onGround = false;
                ridingPlatform = false;
            }
            debugInfo.append("Not on any platform, should fall\n");
        }

        for (IGameObject o : others) {
            if (o.name().startsWith("Platform") || o.name().startsWith("MovingPlatform")) {
                continue;
            }

            if ("VictoryPlatform".equals(o.name())) {
                levelComplete = true;
                SoundFX.play("level_passed.wav");
                System.out.println("Level Complete!");
                continue;
            }

            if (o.name().contains("Enemy")) {
                handleEnemyCollision(o);
            }

            if (o.name().startsWith("Coin")) {
                SoundFX.play("coin.wav");
                collectCoin(o);
            }

            if (o.name().startsWith("Checkpoint")) {
                activateCheckpoint(o);
            }

            if (o.name().startsWith("Powerup")) {
                activatePowerup(o);
                SoundFX.play("power.wav");
            }
        }

        debugInfo.append("After collisions - onGround: ").append(onGround);
        debugInfo.append(", ridingPlatform: ").append(ridingPlatform).append("\n");
    }

    /**
     * Gere colisões com plataformas, incluindo detecção de estar em cima.
     * @param platform Plataforma que colidiu
     * @return true se o jogador está em cima da plataforma
     */
    private boolean handlePlatformCollision(IGameObject platform) {
        double playerBottom = getPlayerBottom();
        double playerTop = getPlayerTop();
        double playerLeft = getPlayerLeft();
        double playerRight = getPlayerRight();

        double platformTop = getPlatformTop(platform);
        double platformBottom = getPlatformBottom(platform);
        double platformLeft = getPlatformLeft(platform);
        double platformRight = getPlatformRight(platform);

        boolean horizontalOverlap = playerRight > platformLeft && playerLeft < platformRight;
        boolean verticalOverlap = playerBottom > platformTop && playerTop < platformBottom;

        if (!horizontalOverlap || !verticalOverlap) {
            return false;
        }

        double depthX, depthY;

        if (playerRight > platformLeft && playerRight <= platformRight) {
            depthX = playerRight - platformLeft;
        } else {
            depthX = platformRight - playerLeft;
        }

        if (playerBottom > platformTop && playerBottom <= platformBottom) {
            depthY = playerBottom - platformTop;
        } else {
            depthY = platformBottom - playerTop;
        }

        boolean onTopOfPlatform = false;

        if (depthY < depthX) {
            if (playerBottom > platformTop && playerBottom <= platformBottom && vy >= 0) {
                gameObject().transform().move(new Ponto(0, platformTop - playerBottom), 0);
                onGround = true;
                vy = 0;
                onTopOfPlatform = true;

                debugInfo.append("Land on platform\n");

                if (platform.name().startsWith("MovingPlatform")) {
                    ridingPlatform = true;
                    if (platform.behaviour() instanceof MovingPlatformBehaviour) {
                        MovingPlatformBehaviour mpb = (MovingPlatformBehaviour) platform.behaviour();
                        double frameTime = 0.016;
                        double dx = mpb.getLastDx() / frameTime;
                        double dy = mpb.getLastDy() / frameTime;
                        platformVelocity = new Ponto(dx, dy);
                        debugInfo.append("Riding moving platform with velocity: ").append(dx).append(", ").append(dy).append("\n");
                    }
                }
            } else if (playerTop < platformBottom && playerTop >= platformTop && vy < 0) {
                gameObject().transform().move(new Ponto(0, platformBottom - playerTop), 0);
                vy = 0;
                debugInfo.append("Hit head on platform\n");
            }
        } else {
            if (!(playerBottom > platformTop && playerBottom <= platformTop + 10 && vy >= 0) &&
                    !(playerTop < platformBottom && playerTop >= platformBottom - 10 && vy < 0)) {

                if (playerRight > platformLeft && playerRight <= platformLeft + depthX + 2) {
                    gameObject().transform().move(new Ponto(platformLeft - playerRight, 0), 0);
                    debugInfo.append("Hit platform from left\n");
                } else if (playerLeft < platformRight && playerLeft >= platformRight - depthX - 2) {
                    gameObject().transform().move(new Ponto(platformRight - playerLeft, 0), 0);
                    debugInfo.append("Hit platform from right\n");
                }
            }
        }

        gameObject().collider().update();
        return onTopOfPlatform;
    }

    /**
     * Gere colisões com inimigos.
     * @param enemy Inimigo que colidiu
     */
    private void handleEnemyCollision(IGameObject enemy) {
        boolean landedOnTop = vy > 0 && getPlayerBottom() < enemy.transform().position().y();

        if (landedOnTop) {
            System.out.println("Enemy defeated!");
            SoundFX.play("jump.wav");
            vy = JUMP_VELOCITY * 0.7;
            debugInfo.append("Defeated enemy, bounce\n");

            enemy.transform().move(new Ponto(10000, 10000), 0);
        } else {
            lives = Math.max(0, lives - 1);
            System.out.println("Hit by enemy! Lives left = " + lives);
            debugInfo.append("Hit by enemy\n");
            SoundFX.play("die.wav");

            if (lives <= 0) {
                System.out.println("Game Over");
            } else {
                respawnAtCheckpoint();
            }
        }
    }

    /**
     * Recolhe uma moeda.
     * @param coin Moeda recolhida
     */
    private void collectCoin(IGameObject coin) {
        coins++;
        System.out.println("Coin collected! Total: " + coins);
        debugInfo.append("Collected coin\n");

        coin.transform().move(new Ponto(10000, 10000), 0);
    }

    /**
     * Activa um checkpoint.
     * @param checkpoint Checkpoint activado
     */
    private void activateCheckpoint(IGameObject checkpoint) {
        lastCheckpoint = new Ponto(checkpoint.transform().position().x(), checkpoint.transform().position().y());
        System.out.println("Checkpoint activated!");
        debugInfo.append("Activated checkpoint\n");
    }

    /**
     * Activa um powerup baseado no seu tipo.
     * @param powerup Powerup activado
     */
    private void activatePowerup(IGameObject powerup) {
        String powerupName = powerup.name();
        String powerupType = "";

        if (powerupName.contains("_")) {
            powerupType = powerupName.substring(powerupName.indexOf("_") + 1).toLowerCase();
        }

        switch (powerupType) {
            case "doublejump":
                setDoubleJumpEnabled(true);
                System.out.println("Double Jump powerup activated!");
                break;
            case "extralife":
                addLife();
                System.out.println("Extra Life powerup activated!");
                break;
            case "speed":
                MOVE_SPEED *= 1.5;
                System.out.println("Speed powerup activated!");
                break;
            default:
                System.out.println("Unknown powerup collected: " + powerupType);
        }

        powerup.transform().move(new Ponto(10000, 10000), 0);
    }

    /**
     * Reposiciona o jogador no último checkpoint.
     */
    private void respawnAtCheckpoint() {
        gameObject().transform().move(
                new Ponto(lastCheckpoint.x() - gameObject().transform().position().x(),
                        lastCheckpoint.y() - gameObject().transform().position().y()),
                0
        );
        gameObject().collider().update();
        vy = 0;
        onGround = false;
        ridingPlatform = false;
        debugInfo.append("Respawned at checkpoint\n");
    }

    private double getPlayerBottom() {
        if (gameObject().collider() instanceof Circulo c) {
            return c.centroid().y() + c.getR();
        } else {
            Poligono p = (Poligono) gameObject().collider();
            return p.getVertices().stream().mapToDouble(Ponto::y).max().orElse(gameObject().transform().position().y());
        }
    }

    private double getPlayerTop() {
        if (gameObject().collider() instanceof Circulo c) {
            return c.centroid().y() - c.getR();
        } else {
            Poligono p = (Poligono) gameObject().collider();
            return p.getVertices().stream().mapToDouble(Ponto::y).min().orElse(gameObject().transform().position().y());
        }
    }

    private double getPlayerLeft() {
        if (gameObject().collider() instanceof Circulo c) {
            return c.centroid().x() - c.getR();
        } else {
            Poligono p = (Poligono) gameObject().collider();
            return p.getVertices().stream().mapToDouble(Ponto::x).min().orElse(gameObject().transform().position().x());
        }
    }

    private double getPlayerRight() {
        if (gameObject().collider() instanceof Circulo c) {
            return c.centroid().x() + c.getR();
        } else {
            Poligono p = (Poligono) gameObject().collider();
            return p.getVertices().stream().mapToDouble(Ponto::x).max().orElse(gameObject().transform().position().x());
        }
    }

    private double getPlatformTop(IGameObject platform) {
        if (platform.collider() instanceof Circulo c) {
            return c.centroid().y() - c.getR();
        } else {
            Poligono p = (Poligono) platform.collider();
            return p.getVertices().stream().mapToDouble(Ponto::y).min().orElse(platform.transform().position().y());
        }
    }

    private double getPlatformBottom(IGameObject platform) {
        if (platform.collider() instanceof Circulo c) {
            return c.centroid().y() + c.getR();
        } else {
            Poligono p = (Poligono) platform.collider();
            return p.getVertices().stream().mapToDouble(Ponto::y).max().orElse(platform.transform().position().y());
        }
    }

    private double getPlatformLeft(IGameObject platform) {
        if (platform.collider() instanceof Circulo c) {
            return c.centroid().x() - c.getR();
        } else {
            Poligono p = (Poligono) platform.collider();
            return p.getVertices().stream().mapToDouble(Ponto::x).min().orElse(platform.transform().position().x());
        }
    }

    private double getPlatformRight(IGameObject platform) {
        if (platform.collider() instanceof Circulo c) {
            return c.centroid().x() + c.getR();
        } else {
            Poligono p = (Poligono) platform.collider();
            return p.getVertices().stream().mapToDouble(Ponto::x).max().orElse(platform.transform().position().x());
        }
    }


    /**
     * Define se o jogador está a andar numa plataforma móvel.
     * @param riding true se estiver a andar numa plataforma
     */
    public void setRidingPlatform(boolean riding) {
        this.ridingPlatform = riding;
    }

    /**
     * Define a velocidade da plataforma em que o jogador está.
     * @param velocity Vector velocidade da plataforma
     */
    public void setRidingPlatformVelocity(Ponto velocity) {
        this.platformVelocity = velocity;
    }

    /**
     * Activa ou desactiva a capacidade de salto duplo.
     * @param enabled true para activar salto duplo
     */
    public void setDoubleJumpEnabled(boolean enabled) {
        this.doubleJumpEnabled = enabled;
    }

    /**
     * Adiciona uma vida extra ao jogador.
     */
    public void addLife() {
        this.lives++;
        System.out.println("Life added! Total lives: " + lives);
    }

    /**
     * Verifica se o jogador está virado para a esquerda.
     * @return true se estiver virado para a esquerda
     */
    public boolean isFacingLeft() {
        return facingLeft;
    }

    /**
     * Obtém a velocidade actual de movimento do jogador.
     * @return Velocidade de movimento
     */
    public double getMoveSpeed() {
        return MOVE_SPEED;
    }

    /**
     * Define a velocidade de movimento do jogador.
     * @param speed Nova velocidade de movimento
     */
    public void setMoveSpeed(double speed) {
        this.MOVE_SPEED = speed;
    }

    /**
     * Obtém o estado actual de animação.
     * @return Estado de animação actual
     */
    public PlayerState getState() {
        return currentState;
    }

    /**
     * Verifica se o nível está completo.
     * @return true se o nível foi completado
     */
    public boolean isLevelComplete() {
        return levelComplete;
    }

    /**
     * Obtém o número de moedas recolhidas.
     * @return Número de moedas
     */
    public int getCoins() {
        return coins;
    }

    /**
     * Obtém o número de vidas restantes.
     * @return Número de vidas
     */
    public int getLives() {
        return lives;
    }
}