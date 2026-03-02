import java.awt.event.MouseEvent;

/**
 * Wrapper para eventos de rato.
 * Encapsula um MouseEvent do AWT para uso no sistema de input do jogo.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
class MouseEventWrapper implements IInputEvent
{
    /** Evento de rato encapsulado */
    public final MouseEvent event;

    /**
     * Cria um wrapper para um evento de rato.
     * @param e Evento de rato a encapsular
     */
    public MouseEventWrapper(MouseEvent e)
    {
        event = e;
    }
}