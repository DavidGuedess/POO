import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

class MouseEventWrapperTest {
    private MouseEvent mouseEvent;
    private MouseEventWrapper wrapper;
    private JPanel testPanel;

    @BeforeEach
    void setUp() {
        testPanel = new JPanel();
        mouseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                100, 150, 1, false);
        wrapper = new MouseEventWrapper(mouseEvent);
    }

    @Test
    void testConstrutorEArmazenamento() {
        assertEquals(mouseEvent, wrapper.event);
    }

    @Test
    void testImplementaIInputEvent() {
        assertTrue(wrapper instanceof IInputEvent);
    }

    @Test
    void testWrapperComDiferentesTiposDeMouseEvent() {
        MouseEvent pressEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_PRESSED,
                System.currentTimeMillis(), 0,
                50, 75, 1, false);
        MouseEventWrapper pressWrapper = new MouseEventWrapper(pressEvent);
        assertEquals(pressEvent, pressWrapper.event);

        MouseEvent releaseEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_RELEASED,
                System.currentTimeMillis(), 0,
                60, 80, 1, false);
        MouseEventWrapper releaseWrapper = new MouseEventWrapper(releaseEvent);
        assertEquals(releaseEvent, releaseWrapper.event);

        MouseEvent moveEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_MOVED,
                System.currentTimeMillis(), 0,
                200, 250, 0, false);
        MouseEventWrapper moveWrapper = new MouseEventWrapper(moveEvent);
        assertEquals(moveEvent, moveWrapper.event);

        MouseEvent dragEvent = new MouseEvent(testPanel, MouseEvent.MOUSE_DRAGGED,
                System.currentTimeMillis(), 0,
                300, 350, 0, false);
        MouseEventWrapper dragWrapper = new MouseEventWrapper(dragEvent);
        assertEquals(dragEvent, dragWrapper.event);
    }

    @Test
    void testWrapperComDiferentesBotoes() {
        MouseEvent leftClick = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                100, 100, 1, false, MouseEvent.BUTTON1);
        MouseEventWrapper leftWrapper = new MouseEventWrapper(leftClick);
        assertEquals(leftClick, leftWrapper.event);

        MouseEvent rightClick = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                100, 100, 1, false, MouseEvent.BUTTON3);
        MouseEventWrapper rightWrapper = new MouseEventWrapper(rightClick);
        assertEquals(rightClick, rightWrapper.event);

        MouseEvent middleClick = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                100, 100, 1, false, MouseEvent.BUTTON2);
        MouseEventWrapper middleWrapper = new MouseEventWrapper(middleClick);
        assertEquals(middleClick, middleWrapper.event);
    }

    @Test
    void testWrapperComDiferentesCoordenadas() {
        int[][] coordenadas = {
                {0, 0}, {10, 20}, {100, 200}, {500, 600}, {-10, -20}
        };

        for (int[] coord : coordenadas) {
            MouseEvent event = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(), 0,
                    coord[0], coord[1], 1, false);
            MouseEventWrapper eventWrapper = new MouseEventWrapper(event);
            assertEquals(event, eventWrapper.event);
            assertTrue(eventWrapper instanceof IInputEvent);
        }
    }

    @Test
    void testWrapperComCliqueDuplo() {
        MouseEvent doubleClick = new MouseEvent(testPanel, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0,
                100, 100, 2, false); // 2 cliques
        MouseEventWrapper doubleWrapper = new MouseEventWrapper(doubleClick);
        assertEquals(doubleClick, doubleWrapper.event);
    }
}