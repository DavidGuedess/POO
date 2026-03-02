import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Optimized main game client with improved performance
 * and better resource management.
 * @author Grupo 5
 * @version 21-05-2025
 */
public class ClienteGUI {
    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;

    private static GameEngine engine;
    private static JFrame frame;
    private static GamePanel gamePanel;
    private static JPanel uiPanel;
    private static JLabel livesLabel;
    private static JLabel coinsLabel;
    private static JLabel levelLabel;
    private static JLabel fpsLabel;

    private static PlayerControllerBehaviour playerBehaviour;
    private static int currentLevel = 1;
    private static final int MAX_LEVELS = 5;
    private static List<String> levelFiles = new ArrayList<>();

    private static Timer fpsUpdateTimer;
    private static int lastFpsValue = 0;

    public static void main(String[] args)
    {

        BackgroundMusic.startFromFile("resources/background_music.wav");
        BackgroundMusic.setVolume(0.25f);

        levelFiles.add("levels/level1.txt");
        levelFiles.add("levels/level2.txt");
        levelFiles.add("levels/level3.txt");
        levelFiles.add("levels/level4.txt");
        levelFiles.add("levels/level5.txt");

        engine = new GameEngine(SCREEN_WIDTH, SCREEN_HEIGHT);

        frame = new JFrame("Improved Platformer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        frame.setLayout(new BorderLayout());
        frame.setResizable(false);

        gamePanel = new GamePanel(engine);
        gamePanel.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        frame.add(gamePanel, BorderLayout.CENTER);

        setupUIPanel();

        InputHandler ih = new InputHandler(engine);
        gamePanel.addKeyListener(ih);
        gamePanel.setFocusable(true);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        loadLevel(currentLevel);

        startFpsCounter();

        gamePanel.requestFocusInWindow();
        GameLoop.setFixedTimeStep(true);
        GameLoop.setShowFps(true);
        GameLoop.start(engine, gamePanel);

        startGameStateChecker();
    }

    /**
     * Sets up the UI panel with lives, coins, level indicators and FPS counter.
     */
    private static void setupUIPanel() {
        uiPanel = new JPanel();
        uiPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        uiPanel.setBackground(new Color(0, 0, 0, 150));

        livesLabel = new JLabel("Lives: 3");
        livesLabel.setForeground(Color.WHITE);
        livesLabel.setFont(new Font("Arial", Font.BOLD, 16));

        coinsLabel = new JLabel("Coins: 0");
        coinsLabel.setForeground(Color.WHITE);
        coinsLabel.setFont(new Font("Arial", Font.BOLD, 16));

        levelLabel = new JLabel("Level: 1");
        levelLabel.setForeground(Color.WHITE);
        levelLabel.setFont(new Font("Arial", Font.BOLD, 16));

        fpsLabel = new JLabel("FPS: 0");
        fpsLabel.setForeground(Color.GREEN);
        fpsLabel.setFont(new Font("Arial", Font.BOLD, 16));

        uiPanel.add(livesLabel);
        uiPanel.add(Box.createHorizontalStrut(20));
        uiPanel.add(coinsLabel);
        uiPanel.add(Box.createHorizontalStrut(20));
        uiPanel.add(levelLabel);
        uiPanel.add(Box.createHorizontalStrut(20));
        uiPanel.add(fpsLabel);

        frame.add(uiPanel, BorderLayout.NORTH);
    }

    /**
     * Start FPS counter update
     */
    private static void startFpsCounter() {
        fpsUpdateTimer = new Timer(500, e -> {
            int currentFps = GameLoop.getFps();
            if (currentFps != lastFpsValue) {
                lastFpsValue = currentFps;
                fpsLabel.setText("FPS: " + currentFps);

                if (currentFps >= 55) {
                    fpsLabel.setForeground(Color.GREEN);
                } else if (currentFps >= 30) {
                    fpsLabel.setForeground(Color.YELLOW);
                } else {
                    fpsLabel.setForeground(Color.RED);
                }
            }
        });
        fpsUpdateTimer.start();
    }

    /**
     * Loads a level by its number with optimized resource management.
     * @param levelNumber The level number to load (1-based)
     */
    private static void loadLevel(int levelNumber) {
        if (levelNumber < 1 || levelNumber > MAX_LEVELS) {
            System.out.println("Invalid level number: " + levelNumber);
            return;
        }

        currentLevel = levelNumber;
        levelLabel.setText("Level: " + currentLevel);

        engine.destroyAll();
        System.gc();

        try {
            String levelFile = levelFiles.get(levelNumber - 1);
            File directory = new File("levels");
            if (!directory.exists()) {
                directory.mkdir();
            }

            File file = new File(levelFile);

            LevelLoader loader = new LevelLoader(engine, SCREEN_WIDTH, SCREEN_HEIGHT);
            IGameObject player = loader.loadLevel(levelFile);

            if (player.behaviour() instanceof PlayerControllerBehaviour) {
                playerBehaviour = (PlayerControllerBehaviour) player.behaviour();
            }

            System.out.println("Level " + levelNumber + " loaded!");

            gamePanel.requestFocusInWindow();

        } catch (IOException e) {
            System.out.println("Error loading level: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Starts a timer to check game state with reduced polling frequency.
     */
    private static void startGameStateChecker() {
        new Timer(250, (ActionEvent e) -> {
            if (playerBehaviour != null) {
                livesLabel.setText("Lives: " + playerBehaviour.getLives());
                coinsLabel.setText("Coins: " + playerBehaviour.getCoins());

                if (playerBehaviour.getLives() <= 0) {
                    showGameOverDialog();
                }

                if (playerBehaviour.isLevelComplete()) {
                    if (currentLevel < MAX_LEVELS) {
                        showLevelCompleteDialog();
                    } else {
                        showGameWonDialog();
                    }
                }
            }
        }).start();
    }

    /**
     * Shows a dialog when the player loses all lives.
     */
    private static void showGameOverDialog() {
        if (fpsUpdateTimer != null) {
            fpsUpdateTimer.stop();
        }

        int option = JOptionPane.showOptionDialog(
                frame,
                "Game Over! Would you like to try again?",
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Retry Level", "Quit"},
                "Retry Level"
        );

        if (option == 0) {
            loadLevel(currentLevel);
            if (fpsUpdateTimer != null) {
                fpsUpdateTimer.start();
            }
        } else {
            System.exit(0);
        }
    }

    /**
     * Shows a dialog when the player completes a level.
     */
    private static void showLevelCompleteDialog() {
        if (fpsUpdateTimer != null) {
            fpsUpdateTimer.stop();
        }

        int option = JOptionPane.showOptionDialog(
                frame,
                "Level " + currentLevel + " Complete! Ready for the next level?",
                "Level Complete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Next Level", "Retry Level"},
                "Next Level"
        );

        if (option == 0) {
            loadLevel(currentLevel + 1);
        } else {
            loadLevel(currentLevel);
        }

        if (fpsUpdateTimer != null) {
            fpsUpdateTimer.start();
        }
    }

    /**
     * Shows a dialog when the player completes all levels.
     */
    private static void showGameWonDialog() {
        if (fpsUpdateTimer != null) {
            fpsUpdateTimer.stop();
        }

        int option = JOptionPane.showOptionDialog(
                frame,
                "Congratulations! You've completed all levels!\nTotal Coins: " + playerBehaviour.getCoins(),
                "Game Complete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Play Again", "Quit"},
                "Play Again"
        );

        if (option == 0) {
            loadLevel(1);
            if (fpsUpdateTimer != null) {
                fpsUpdateTimer.start();
            }
        } else {
            System.exit(0);
        }
    }
}