import java.awt.event.KeyEvent;

/**
 * Wrapper para eventos de teclado.
 * Encapsula um KeyEvent do AWT para uso no sistema de input do jogo.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
class KeyEventWrapper implements IInputEvent
{
    /** Evento de teclado encapsulado */
    public final KeyEvent event;

    /**
     * Cria um wrapper para um evento de teclado.
     * @param e Evento de teclado a encapsular
     */
    KeyEventWrapper(KeyEvent e)
    {
        event = e;
    }
}