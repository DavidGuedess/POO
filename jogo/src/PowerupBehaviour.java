/**
 * Comportamento melhorado para powerups com efeitos específicos para diferentes tipos.
 * Gere a animação visual e aplicação de efeitos aos jogadores.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class PowerupBehaviour extends Behaviour {
    private String type;
    private boolean collected = false;
    private double rotationSpeed = 45.0;
    private double pulseTime = 0;
    private double pulseFrequency = 1.0;

    /** Duração do efeito de velocidade em segundos */
    private static final double SPEED_DURATION = 10.0;

    /** Duração do efeito de salto duplo em segundos */
    private static final double DOUBLE_JUMP_DURATION = 15.0;

    /** Multiplicador de velocidade */
    private static final double SPEED_MULTIPLIER = 1.5;

    /**
     * Cria um novo comportamento de powerup.
     * @param type Tipo de powerup (doublejump, extralife, speed)
     */
    public PowerupBehaviour(String type) {
        this.type = type;
    }

    /**
     * Actualiza o comportamento do powerup a cada frame.
     * Aplica animações de rotação e pulsação.
     * @param dt Delta time
     * @param ie Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie) {
        if (collected) return;

        gameObject().transform().rotate(rotationSpeed * dt);

        pulseTime += dt;
        double scaleFactor = 1.0 + 0.1 * Math.sin(pulseTime * Math.PI * 2 * pulseFrequency);

        gameObject().transform().scale(scaleFactor - gameObject().transform().scale());

        gameObject().collider().update();
    }

    /**
     * Gere colisões com outros objectos.
     * Quando o jogador toca no powerup, aplica o efeito correspondente.
     * @param others Lista de objectos que colidiram com o powerup
     */
    @Override
    public void onCollision(java.util.List<IGameObject> others) {
        if (collected) return;

        for (IGameObject other : others) {
            if ("Player".equals(other.name())) {
                collected = true;

                applyPowerupEffect(other);

                gameObject().transform().move(
                        new Ponto(10000, 10000),
                        0
                );

                break;
            }
        }
    }

    /**
     * Aplica o efeito apropriado baseado no tipo de powerup.
     * @param player O objecto jogador
     */
    private void applyPowerupEffect(IGameObject player) {
        if (player.behaviour() instanceof PlayerControllerBehaviour playerController) {
            switch (type.toLowerCase()) {
                case "doublejump":
                    applyDoubleJumpEffect(playerController);
                    break;
                case "extralife":
                    applyExtraLifeEffect(playerController);
                    break;
                case "speed":
                    applySpeedEffect(playerController);
                    break;
                default:
                    System.out.println("Unknown powerup type: " + type);
            }
        } else {
            System.out.println("Player doesn't have PlayerControllerBehaviour!");
        }
    }

    /**
     * Dá ao jogador a capacidade de salto duplo por tempo limitado.
     * @param playerController Controlador do jogador
     */
    private void applyDoubleJumpEffect(PlayerControllerBehaviour playerController) {
        System.out.println("Powerup DoubleJump collected! Can now double jump for " + DOUBLE_JUMP_DURATION + " seconds");

        playerController.setDoubleJumpEnabled(true);

        java.util.Timer timer = new java.util.Timer();
        timer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                playerController.setDoubleJumpEnabled(false);
                System.out.println("Double jump powerup expired!");
            }
        }, (long)(DOUBLE_JUMP_DURATION * 1000));

        createPowerupEffect(playerController.gameObject(), java.awt.Color.BLUE);
    }

    /**
     * Dá ao jogador uma vida extra.
     * @param playerController Controlador do jogador
     */
    private void applyExtraLifeEffect(PlayerControllerBehaviour playerController) {
        System.out.println("Powerup ExtraLife collected! +1 life");

        playerController.addLife();

        createPowerupEffect(playerController.gameObject(), java.awt.Color.RED);
    }

    /**
     * Aumenta a velocidade do jogador por tempo limitado.
     * @param playerController Controlador do jogador
     */
    private void applySpeedEffect(PlayerControllerBehaviour playerController) {
        System.out.println("Powerup Speed collected! Movement speed increased for " + SPEED_DURATION + " seconds");

        double originalSpeed = playerController.getMoveSpeed();

        playerController.setMoveSpeed(originalSpeed * SPEED_MULTIPLIER);

        java.util.Timer timer = new java.util.Timer();
        timer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                playerController.setMoveSpeed(originalSpeed);
                System.out.println("Speed powerup expired!");
            }
        }, (long)(SPEED_DURATION * 1000));

        createPowerupEffect(playerController.gameObject(), java.awt.Color.GREEN);
    }

    /**
     * Cria um efeito visual de partículas em torno do jogador quando um powerup é recolhido.
     * @param player Objecto jogador
     * @param color Cor do efeito
     */
    private void createPowerupEffect(IGameObject player, java.awt.Color color) {
        System.out.println("Visual effect: " + color + " particles around player");
    }

    /**
     * Obtém o tipo de powerup.
     * @return Tipo do powerup
     */
    public String getType() {
        return type;
    }
}