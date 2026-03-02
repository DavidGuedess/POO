import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

class InputHandlerTest {

    private static class TestGameEngine extends GameEngine {
        private IInputEvent lastInput;
        private int inputCount = 0;

        public TestGameEngine() {
            super(800, 600);
        }

        @Override
        public void receiveInput(IInputEvent ie) {
            lastInput = ie;
            inputCount++;
        }

        public IInputEvent getLastInput() { return lastInput; }
        public int getInputCount() { return inputCount; }
    }

    private TestGameEngine gameEngine;
    private InputHandler inputHandler;
    private JPanel testPanel;

    @BeforeEach
    void setUp() {
        gameEngine = new TestGameEngine();
        inputHandler = new InputHandler(gameEngine);
        testPanel = new JPanel();
    }

    @Test
    void testConstrutorComGameEngine() {
        InputHandler handler = new InputHandler(gameEngine);
        assertNotNull(handler);
    }

    @Test
    void testKeyPressed() {
        KeyEvent keyEvent = new KeyEvent(testPanel, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_SPACE, ' ');

        inputHandler.keyPressed(keyEvent);

        assertEquals(1, gameEngine.getInputCount());
        assertTrue(gameEngine.getLastInput() instanceof KeyEventWrapper);

        KeyEventWrapper wrapper = (KeyEventWrapper) gameEngine.getLastInput();
        assertEquals(keyEvent, wrapper.event);
    }

    @Test
    void testKeyReleased() {
        KeyEvent keyEvent = new KeyEvent(testPanel, KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_A, 'a');

        inputHandler.keyReleased(keyEvent);

        assertEquals(1, gameEngine.getInputCount());
        assertTrue(gameEngine.getLastInput() instanceof KeyEventWrapper);
    }

    @Test
    void testKeyTyped() {
        KeyEvent keyEvent = new KeyEvent(testPanel, KeyEvent.KEY_TYPED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_UNDEFINED, 'x');

        assertDoesNotThrow(() -> inputHandler.keyTyped(keyEvent));

        assertEquals(0, gameEngine.getInputCount());
    }

    @Test
    void testMouseClicked() {
        MouseEvent mouseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                100, 100, 1, false);

        inputHandler.mouseClicked(mouseEvent);

        assertEquals(1, gameEngine.getInputCount());
        assertTrue(gameEngine.getLastInput() instanceof MouseEventWrapper);

        MouseEventWrapper wrapper = (MouseEventWrapper) gameEngine.getLastInput();
        assertEquals(mouseEvent, wrapper.event);
    }

    @Test
    void testMousePressed() {
        MouseEvent mouseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_PRESSED,
                System.currentTimeMillis(), 0,
                50, 50, 1, false);

        assertDoesNotThrow(() -> inputHandler.mousePressed(mouseEvent));
        assertEquals(0, gameEngine.getInputCount());
    }

    @Test
    void testMouseDragged() {
        MouseEvent mouseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_DRAGGED,
                System.currentTimeMillis(), 0,
                75, 75, 0, false);

        inputHandler.mouseDragged(mouseEvent);

        assertEquals(1, gameEngine.getInputCount());
        assertTrue(gameEngine.getLastInput() instanceof MouseEventWrapper);
    }

    @Test
    void testMouseMoved() {
        MouseEvent mouseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_MOVED,
                System.currentTimeMillis(), 0,
                200, 150, 0, false);

        inputHandler.mouseMoved(mouseEvent);

        assertEquals(1, gameEngine.getInputCount());
        assertTrue(gameEngine.getLastInput() instanceof MouseEventWrapper);
    }

    @Test
    void testMultipleInputs() {
        KeyEvent keyEvent = new KeyEvent(testPanel, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0,
                KeyEvent.VK_LEFT, KeyEvent.CHAR_UNDEFINED);

        MouseEvent mouseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                10, 10, 1, false);

        inputHandler.keyPressed(keyEvent);
        inputHandler.mouseClicked(mouseEvent);

        assertEquals(2, gameEngine.getInputCount());
        assertTrue(gameEngine.getLastInput() instanceof MouseEventWrapper);
    }
}