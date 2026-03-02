import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double xA = scanner.nextDouble();
        double yA = scanner.nextDouble();
        double anguloRotacao = scanner.nextDouble();
        double afastamentoBA = scanner.nextDouble();
        double raioA = scanner.nextDouble();
        double raioB = scanner.nextDouble();
        double distanciaDeslocar = scanner.nextDouble();
        int numeroMoves = scanner.nextInt();

        Ponto pontoA = new Ponto(xA, yA);

        double radianos = Math.toRadians(anguloRotacao);
        double xB = xA + afastamentoBA * Math.cos(radianos);
        double yB = yA + afastamentoBA * Math.sin(radianos);
        Ponto pontoB = new Ponto(xB, yB);

        GameEngine engine = new GameEngine();

        Transform transformA = new Transform(pontoA.x(), pontoA.y(), 0, 0.0, 1.0);
        Transform transformB = new Transform(pontoB.x(), pontoB.y(), 0, 0.0, 1.0);

        Circulo circuloA = new Circulo(transformA, raioA);
        Circulo circuloB = new Circulo(transformB, raioB);

        double distanciaAB = pontoA.distance(pontoB);
        double deltaXA = (pontoB.x() - pontoA.x()) / distanciaAB * distanciaDeslocar;
        double deltaYA = (pontoB.y() - pontoA.y()) / distanciaAB * distanciaDeslocar;
        double deltaXB = -deltaXA;
        double deltaYB = -deltaYA;

        MovingBehaviour behaviourA = new MovingBehaviour();
        MovingBehaviour behaviourB = new MovingBehaviour();

        Motion motionA = new Motion(deltaXA, deltaYA, 0, 0, 0);
        Motion motionB = new Motion(deltaXB, deltaYB, 0, 0, 0);

        GameObject objectA = new GameObject("CirculoA", transformA, circuloA, motionA, behaviourA);
        GameObject objectB = new GameObject("CirculoB", transformB, circuloB, motionB, behaviourB);

        engine.addEnabled(objectA);
        engine.addEnabled(objectB);

        engine.simulateFrames(numeroMoves);

        int movesEmColisao = MovingBehaviour.getCollisionCount();
        System.out.println(movesEmColisao);

        scanner.close();
    }
}