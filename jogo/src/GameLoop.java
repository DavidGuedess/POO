import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ciclo de jogo melhorado com passo de tempo fixo e cronometragem aprimorada.
 * Controla a execução contínua do jogo e monitorização de desempenho.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class GameLoop {
    /** FPS alvo do jogo */
    private static final int TARGET_FPS = 60;

    /** Passo de tempo fixo em segundos */
    private static final double FIXED_TIME_STEP = 1.0 / TARGET_FPS;

    /** Atraso fixo em milissegundos */
    private static final long FIXED_DELAY_MS = 1000 / TARGET_FPS;

    private static int frameCount = 0;
    private static int fpsCount = 0;
    private static long lastFpsTime = 0;

    private static Timer fpsTimer;
    private static Timer gameTimer;
    private static long lastUpdateTime;
    private static double accumulator = 0;

    private static boolean showFps = true;
    private static boolean useFixedTimeStep = true;

    /**
     * Inicia um ciclo de jogo optimizado.
     * @param engine Motor do jogo a executar
     * @param panel Painel de renderização
     */
    public static void start(GameEngine engine, GamePanel panel) {
        lastUpdateTime = System.nanoTime();
        lastFpsTime = System.currentTimeMillis();

        fpsTimer = new Timer(1000, e -> {
            if (showFps) {
                System.out.println("FPS: " + fpsCount);
            }
            fpsCount = 0;
        });
        fpsTimer.start();

        // Escolhe o tipo de ciclo baseado na configuração
        if (useFixedTimeStep) {
            startFixedStepLoop(engine, panel);
        } else {
            startVariableStepLoop(engine, panel);
        }
    }

    /**
     * Inicia um ciclo de jogo com passo de tempo fixo para física mais estável.
     * @param engine Motor do jogo
     * @param panel Painel de renderização
     */
    private static void startFixedStepLoop(GameEngine engine, GamePanel panel) {
        gameTimer = new Timer(1, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long currentTime = System.nanoTime();
                double deltaTime = (currentTime - lastUpdateTime) / 1_000_000_000.0;
                lastUpdateTime = currentTime;

                if (deltaTime > 0.25) {
                    deltaTime = 0.25;
                }

                accumulator += deltaTime;

                boolean updated = false;
                while (accumulator >= FIXED_TIME_STEP) {
                    engine.simulateFrame();
                    accumulator -= FIXED_TIME_STEP;
                    updated = true;
                }

                if (updated) {
                    panel.repaint();
                    fpsCount++;
                }

                long processingTime = System.nanoTime() - currentTime;
                long processingMs = processingTime / 1_000_000;
                int delay = (int) Math.max(1, FIXED_DELAY_MS - processingMs);
                gameTimer.setDelay(delay);
            }
        });

        gameTimer.setInitialDelay(0);
        gameTimer.start();
    }

    /**
     * Inicia um ciclo de jogo com passo de tempo variável (abordagem original).
     * @param engine Motor do jogo
     * @param panel Painel de renderização
     */
    private static void startVariableStepLoop(GameEngine engine, GamePanel panel) {
        int fps = 60;
        int delay = 1000 / fps;

        gameTimer = new Timer(delay, e -> {
            engine.simulateFrame();
            panel.repaint();
            fpsCount++;
        });
        gameTimer.start();
    }

    /**
     * Activa ou desactiva o contador de FPS.
     * @param show true para mostrar FPS na consola
     */
    public static void setShowFps(boolean show) {
        showFps = show;
    }

    /**
     * Activa ou desactiva o passo de tempo fixo.
     * @param fixed true para usar passo de tempo fixo
     */
    public static void setFixedTimeStep(boolean fixed) {
        if (useFixedTimeStep != fixed) {
            useFixedTimeStep = fixed;

            if (gameTimer != null) {
                gameTimer.stop();
                if (useFixedTimeStep) {
                    startFixedStepLoop(null, null);
                } else {
                    startVariableStepLoop(null, null);
                }
            }
        }
    }

    /**
     * Obtém a contagem actual de FPS.
     * @return FPS actual
     */
    public static int getFps() {
        return fpsCount;
    }
}