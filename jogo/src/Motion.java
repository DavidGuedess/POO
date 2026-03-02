/**
 * Representa o movimento de um objecto do jogo.
 * Armazena velocidades linear e angular, bem como alterações de camada e escala.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public class Motion
{
    /** Velocidade horizontal */
    public double vx;

    /** Velocidade vertical */
    public double vy;

    /** Alteração de camada por frame */
    public int dLayer;

    /** Velocidade angular (graus por segundo) */
    public double dTheta;

    /** Alteração de escala por frame */
    public double dScale;

    /**
     * Cria um novo objecto Motion com os valores especificados.
     * @param vx Velocidade horizontal
     * @param vy Velocidade vertical
     * @param dLayer Alteração de camada por frame
     * @param dTheta Velocidade angular em graus por segundo
     * @param dScale Alteração de escala por frame
     */
    public Motion(double vx, double vy, int dLayer, double dTheta, double dScale)
    {
        this.vx = vx;
        this.vy = vy;
        this.dLayer = dLayer;
        this.dTheta = dTheta;
        this.dScale = dScale;
    }
}