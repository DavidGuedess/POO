import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;

class KeyEventWrapperTest {
    private KeyEvent keyEvent;
    private KeyEventWrapper wrapper;
    private JPanel testPanel;

    @BeforeEach
    void setUp() {
        testPanel = new JPanel();
        keyEvent = new KeyEvent(testPanel, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_SPACE, ' ');
        wrapper = new KeyEventWrapper(keyEvent);
    }

    @Test
    void testConstrutorEArmazenamento() {
        assertEquals(keyEvent, wrapper.event);
    }

    @Test
    void testImplementaIInputEvent() {
        assertTrue(wrapper instanceof IInputEvent);
    }

    @Test
    void testWrapperComDiferentesTiposDeKeyEvent() {
        KeyEvent releaseEvent = new KeyEvent(testPanel, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_A, 'a');
        KeyEventWrapper releaseWrapper = new KeyEventWrapper(releaseEvent);
        assertEquals(releaseEvent, releaseWrapper.event);

        KeyEvent typeEvent = new KeyEvent(testPanel, KeyEvent.KEY_TYPED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_UNDEFINED, 'x');
        KeyEventWrapper typeWrapper = new KeyEventWrapper(typeEvent);
        assertEquals(typeEvent, typeWrapper.event);
    }

    @Test
    void testWrapperComTeclasEspeciais() {
        KeyEvent[] specialKeys = {
                new KeyEvent(testPanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_LEFT, KeyEvent.CHAR_UNDEFINED),
                new KeyEvent(testPanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_RIGHT, KeyEvent.CHAR_UNDEFINED),
                new KeyEvent(testPanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_UP, KeyEvent.CHAR_UNDEFINED),
                new KeyEvent(testPanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_DOWN, KeyEvent.CHAR_UNDEFINED),
                new KeyEvent(testPanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_ENTER, '\n'),
                new KeyEvent(testPanel, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED)
        };

        for (KeyEvent specialKey : specialKeys) {
            KeyEventWrapper specialWrapper = new KeyEventWrapper(specialKey);
            assertEquals(specialKey, specialWrapper.event);
            assertTrue(specialWrapper instanceof IInputEvent);
        }
    }

    @Test
    void testWrapperComModifiers() {
        KeyEvent ctrlEvent = new KeyEvent(testPanel, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), KeyEvent.CTRL_DOWN_MASK,
                KeyEvent.VK_C, 'c');
        KeyEventWrapper ctrlWrapper = new KeyEventWrapper(ctrlEvent);
        assertEquals(ctrlEvent, ctrlWrapper.event);

        KeyEvent shiftEvent = new KeyEvent(testPanel, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), KeyEvent.SHIFT_DOWN_MASK,
                KeyEvent.VK_A, 'A');
        KeyEventWrapper shiftWrapper = new KeyEventWrapper(shiftEvent);
        assertEquals(shiftEvent, shiftWrapper.event);
    }
}