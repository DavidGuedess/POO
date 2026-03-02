import java.util.List;

/**
 * Comportamento para plataformas móveis que se movem entre dois pontos.
 * As plataformas transportam objectos que estejam em cima delas.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class MovingPlatformBehaviour extends Behaviour {
    private Ponto startPoint;
    private Ponto endPoint;
    private double speed;
    private double progress = 0.0;
    private boolean movingToEnd = true;
    private double lastDx = 0;
    private double lastDy = 0;

    /** Lista de objectos que estão a ser transportados pela plataforma */
    private List<IGameObject> ridingObjects = new java.util.ArrayList<>();

    /**
     * Cria um novo comportamento de plataforma móvel.
     * @param startPoint Ponto inicial do movimento
     * @param endPoint Ponto final do movimento
     * @param speed Velocidade de movimento em unidades por segundo
     */
    public MovingPlatformBehaviour(Ponto startPoint, Ponto endPoint, double speed) {
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        this.speed = speed;
    }

    /**
     * Inicializa a plataforma posicionando-a no ponto inicial.
     */
    @Override
    public void onInit() {
        gameObject().transform().move(
                new Ponto(startPoint.x() - gameObject().transform().position().x(),
                        startPoint.y() - gameObject().transform().position().y()),
                0
        );
    }

    /**
     * Actualiza o movimento da plataforma e transporta objectos.
     * @param dt Delta time
     * @param ie Eventos de input
     */
    @Override
    public void onUpdate(double dt, IInputEvent ie) {
        double totalDistance = startPoint.distance(endPoint);

        double moveDistance = speed * dt;
        double progressDelta = moveDistance / totalDistance;

        double oldProgress = progress;

        if (movingToEnd) {
            progress += progressDelta;
            if (progress >= 1.0) {
                progress = 1.0;
                movingToEnd = false;
            }
        } else {
            progress -= progressDelta;
            if (progress <= 0.0) {
                progress = 0.0;
                movingToEnd = true;
            }
        }

        double newX = startPoint.x() + (endPoint.x() - startPoint.x()) * progress;
        double newY = startPoint.y() + (endPoint.y() - startPoint.y()) * progress;

        double oldX = startPoint.x() + (endPoint.x() - startPoint.x()) * oldProgress;
        double oldY = startPoint.y() + (endPoint.y() - startPoint.y()) * oldProgress;

        lastDx = newX - oldX;
        lastDy = newY - oldY;

        gameObject().transform().move(
                new Ponto(newX - gameObject().transform().position().x(),
                        newY - gameObject().transform().position().y()),
                0
        );

        for (int i = ridingObjects.size() - 1; i >= 0; i--) {
            IGameObject rider = ridingObjects.get(i);
            rider.transform().move(new Ponto(lastDx, lastDy), 0);
            rider.collider().update();
        }

        gameObject().collider().update();

        ridingObjects.clear();
    }

    /**
     * Gere colisões detectando objectos que estão em cima da plataforma.
     * @param others Lista de objectos que colidiram com a plataforma
     */
    @Override
    public void onCollision(java.util.List<IGameObject> others) {
        for (IGameObject other : others) {
            boolean isOnTop = isObjectOnTopOfPlatform(other);

            if (isOnTop) {
                if (!ridingObjects.contains(other)) {
                    ridingObjects.add(other);
                }

                if (other.name().equals("Player") && other.behaviour() instanceof PlayerControllerBehaviour) {
                    PlayerControllerBehaviour pcb = (PlayerControllerBehaviour) other.behaviour();
                    pcb.setRidingPlatform(true);
                    pcb.setRidingPlatformVelocity(new Ponto(lastDx / 0.016, lastDy / 0.016));
                }
            }
        }
    }

    /**
     * Determina se um objecto está actualmente em cima desta plataforma.
     * @param obj Objecto a verificar
     * @return true se o objecto estiver em cima da plataforma
     */
    private boolean isObjectOnTopOfPlatform(IGameObject obj) {
        double platformTop = getPlatformTop();
        double objectBottom = getObjectBottom(obj);
        double platformLeft = getPlatformLeft();
        double platformRight = getPlatformRight();
        double objectLeft = getObjectLeft(obj);
        double objectRight = getObjectRight(obj);

        boolean horizontalOverlap = objectRight > platformLeft && objectLeft < platformRight;

        return Math.abs(objectBottom - platformTop) < 5 && horizontalOverlap;
    }

    /**
     * Calcula a coordenada Y do topo da plataforma.
     * @return Coordenada Y do topo
     */
    private double getPlatformTop() {
        if (gameObject().collider() instanceof Poligono p) {
            List<Ponto> verts = p.getVertices();
            return verts.stream().mapToDouble(Ponto::y).min().orElse(gameObject().transform().position().y());
        }
        return gameObject().transform().position().y();
    }

    /**
     * Calcula a coordenada X do lado esquerdo da plataforma.
     * @return Coordenada X do lado esquerdo
     */
    private double getPlatformLeft() {
        if (gameObject().collider() instanceof Poligono p) {
            List<Ponto> verts = p.getVertices();
            return verts.stream().mapToDouble(Ponto::x).min().orElse(gameObject().transform().position().x());
        }
        return gameObject().transform().position().x();
    }

    /**
     * Calcula a coordenada X do lado direito da plataforma.
     * @return Coordenada X do lado direito
     */
    private double getPlatformRight() {
        if (gameObject().collider() instanceof Poligono p) {
            List<Ponto> verts = p.getVertices();
            return verts.stream().mapToDouble(Ponto::x).max().orElse(gameObject().transform().position().x());
        }
        return gameObject().transform().position().x();
    }

    /**
     * Calcula a coordenada Y da parte inferior de um objecto.
     * @param obj Objecto a analisar
     * @return Coordenada Y da parte inferior
     */
    private double getObjectBottom(IGameObject obj) {
        if (obj.collider() instanceof Circulo c) {
            return c.centroid().y() + c.getR();
        } else if (obj.collider() instanceof Poligono p) {
            return p.getVertices().stream().mapToDouble(Ponto::y).max().orElse(obj.transform().position().y());
        }
        return obj.transform().position().y();
    }

    /**
     * Calcula a coordenada X do lado esquerdo de um objecto.
     * @param obj Objecto a analisar
     * @return Coordenada X do lado esquerdo
     */
    private double getObjectLeft(IGameObject obj) {
        if (obj.collider() instanceof Circulo c) {
            return c.centroid().x() - c.getR();
        } else if (obj.collider() instanceof Poligono p) {
            return p.getVertices().stream().mapToDouble(Ponto::x).min().orElse(obj.transform().position().x());
        }
        return obj.transform().position().x();
    }

    /**
     * Calcula a coordenada X do lado direito de um objecto.
     * @param obj Objecto a analisar
     * @return Coordenada X do lado direito
     */
    private double getObjectRight(IGameObject obj) {
        if (obj.collider() instanceof Circulo c) {
            return c.centroid().x() + c.getR();
        } else if (obj.collider() instanceof Poligono p) {
            return p.getVertices().stream().mapToDouble(Ponto::x).max().orElse(obj.transform().position().x());
        }
        return obj.transform().position().x();
    }

    /**
     * Obtém o último deslocamento horizontal da plataforma.
     * @return Deslocamento em X no último frame
     */
    public double getLastDx() {
        return lastDx;
    }

    /**
     * Obtém o último deslocamento vertical da plataforma.
     * @return Deslocamento em Y no último frame
     */
    public double getLastDy() {
        return lastDy;
    }
}