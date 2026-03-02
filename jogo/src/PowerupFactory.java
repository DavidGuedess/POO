/**
 * Fábrica para criação de diferentes tipos de powerups.
 * Centraliza a criação de objectos powerup com configurações específicas.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class PowerupFactory {

    /**
     * Cria um objecto powerup do tipo especificado.
     * @param type Tipo de powerup (doublejump, extralife, speed)
     * @param x Coordenada X da posição
     * @param y Coordenada Y da posição
     * @param radius Raio de colisão do powerup
     * @return Objecto GameObject configurado como powerup
     */
    public static GameObject createPowerup(String type, double x, double y, double radius) {
        String name = "Powerup_" + type;
        Transform transform = new Transform(x, y, 0, 0, 1);
        Collider collider = new Circulo(transform, radius);
        Motion motion = new Motion(0, 0, 0, 0, 0);
        PowerupBehaviour behaviour = new PowerupBehaviour(type);

        return new GameObject(name, transform, collider, motion, behaviour);
    }
}