import javax.swing.*;

/**
 * Janela principal do jogo utilizando Swing.
 * Configura a janela com dimensões específicas e adiciona o painel de jogo.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class GameWindow extends JFrame
{
    /**
     * Cria uma nova janela de jogo com as dimensões especificadas.
     * @param width Largura da janela em píxeis
     * @param height Altura da janela em píxeis
     * @param panel Painel de jogo a ser adicionado à janela
     */
    public GameWindow(int width, int height, GamePanel panel)
    {
        super("Jogo 2D");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(width, height);
        setLocationRelativeTo(null);
        add(panel);
        setVisible(true);
    }
}