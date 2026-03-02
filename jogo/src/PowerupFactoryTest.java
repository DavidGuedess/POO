import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PowerupFactoryTest {

    @Test
    void testCreateDoubleJumpPowerup() {
        GameObject powerup = PowerupFactory.createPowerup("DoubleJump", 100.0, 200.0, 25.0);

        assertEquals("Powerup_DoubleJump", powerup.name());
        assertEquals(100.0, powerup.transform().position().x());
        assertEquals(200.0, powerup.transform().position().y());
        assertTrue(powerup.collider() instanceof Circulo);
        assertTrue(powerup.behaviour() instanceof PowerupBehaviour);
    }

    @Test
    void testCreateExtraLifePowerup() {
        GameObject powerup = PowerupFactory.createPowerup("ExtraLife", 50.0, 75.0, 20.0);

        assertEquals("Powerup_ExtraLife", powerup.name());
        assertEquals(50.0, powerup.transform().position().x());
        assertEquals(75.0, powerup.transform().position().y());
    }

    @Test
    void testCreateSpeedPowerup() {
        GameObject powerup = PowerupFactory.createPowerup("Speed", 300.0, 400.0, 30.0);

        assertEquals("Powerup_Speed", powerup.name());
        assertEquals(300.0, powerup.transform().position().x());
        assertEquals(400.0, powerup.transform().position().y());
    }

    @Test
    void testPowerupColliderRadius() {
        GameObject powerup = PowerupFactory.createPowerup("Test", 0.0, 0.0, 15.0);
        Circulo collider = (Circulo) powerup.collider();

        assertEquals(15.0, collider.getR());
    }

    @Test
    void testPowerupMotionAndTransform() {
        GameObject powerup = PowerupFactory.createPowerup("TestMotion", 150.0, 250.0, 10.0);

        assertNotNull(powerup.getMotion());
        assertEquals(0.0, powerup.getMotion().vx);
        assertEquals(0.0, powerup.getMotion().vy);

        assertEquals(150.0, powerup.transform().position().x());
        assertEquals(250.0, powerup.transform().position().y());
        assertEquals(0, powerup.transform().layer());
        assertEquals(1.0, powerup.transform().scale());
    }

    @Test
    void testPowerupBehaviourType() {
        GameObject doubleJumpPowerup = PowerupFactory.createPowerup("DoubleJump", 0.0, 0.0, 10.0);
        PowerupBehaviour behaviour = (PowerupBehaviour) doubleJumpPowerup.behaviour();

        assertEquals("DoubleJump", behaviour.getType());
    }
}