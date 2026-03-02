import java.awt.event.*;

/**
 * Gestor de eventos de input que captura entradas do teclado e rato
 * e as envia ao motor do jogo.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class InputHandler implements KeyListener, MouseListener, MouseMotionListener
{
    private final GameEngine engine;

    /**
     * Cria um novo gestor de input.
     * @param engine Motor do jogo que receberá os eventos
     */
    public InputHandler(GameEngine engine)
    {
        this.engine = engine;
    }

    /**
     * Chamado quando uma tecla é pressionada.
     * @param e Evento de tecla
     */
    @Override
    public void keyPressed(KeyEvent e)
    {
        engine.receiveInput(new KeyEventWrapper(e));
    }

    /**
     * Chamado quando uma tecla é libertada.
     * @param e Evento de tecla
     */
    @Override
    public void keyReleased(KeyEvent e)
    {
        engine.receiveInput(new KeyEventWrapper(e));
    }

    /**
     * Chamado quando uma tecla é digitada.
     * Implementação vazia.
     * @param e Evento de tecla
     */
    @Override
    public void keyTyped(KeyEvent e)
    {

    }

    /**
     * Chamado quando um botão do rato é clicado.
     * @param e Evento de rato
     */
    @Override
    public void mouseClicked(MouseEvent e)
    {
        engine.receiveInput(new MouseEventWrapper(e));
    }

    /**
     * Chamado quando um botão do rato é pressionado.
     * Implementação vazia.
     * @param e Evento de rato
     */
    @Override
    public void mousePressed(MouseEvent e)
    {

    }

    /**
     * Chamado quando um botão do rato é libertado.
     * Implementação vazia.
     * @param e Evento de rato
     */
    @Override
    public void mouseReleased(MouseEvent e)
    {

    }

    /**
     * Chamado quando o cursor entra na área do componente.
     * Implementação vazia.
     * @param e Evento de rato
     */
    @Override
    public void mouseEntered(MouseEvent e)
    {

    }

    /**
     * Chamado quando o cursor sai da área do componente.
     * Implementação vazia.
     * @param e Evento de rato
     */
    @Override
    public void mouseExited(MouseEvent e)
    {

    }

    /**
     * Chamado quando o rato é arrastado com um botão pressionado.
     * @param e Evento de rato
     */
    @Override
    public void mouseDragged(MouseEvent e)
    {
        engine.receiveInput(new MouseEventWrapper(e));
    }

    /**
     * Chamado quando o rato é movido sem botões pressionados.
     * @param e Evento de rato
     */
    @Override
    public void mouseMoved(MouseEvent e)
    {
        engine.receiveInput(new MouseEventWrapper(e));
    }
}