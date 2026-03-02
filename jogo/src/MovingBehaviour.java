import java.util.List;
import java.util.Objects;

/**
 * Behaviour que move o objeto em direção a um alvo e conta colisões
 */
class MovingBehaviour implements IBehaviour {
    private IGameObject gameObject;
    private static int collisionCount = 0;

    public MovingBehaviour() {
    }

    @Override
    public void gameObject(IGameObject go) {
        this.gameObject = go;
    }

    @Override
    public IGameObject gameObject() {
        return gameObject;
    }

    @Override
    public void onInit() {

    }

    @Override
    public void onEnabled() {

    }

    @Override
    public void onDisabled() {

    }

    @Override
    public void onDestroy() {

    }

    @Override
    public void onUpdate(double deltaTime, IInputEvent inputEvent) {
        Motion motion = gameObject.getMotion();
        gameObject.transform().move(new Ponto(motion.vx, motion.vy), 0);

        if (gameObject.collider() instanceof Circulo) {
            gameObject.collider().update();
        }
    }

    @Override
    public void onCollision(List<IGameObject> collisions) {
        if (gameObject.name().equals("CirculoA")){
            collisionCount++;
        }
    }

    public static int getCollisionCount() {
        return collisionCount;
    }
}