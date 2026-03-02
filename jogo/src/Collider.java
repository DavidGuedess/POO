/**
 * Classe abstrata base para todos os colisores do jogo.
 * Implementa funcionalidades comuns e define métodos abstratos
 * para detecção de colisões específicas.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public abstract class Collider extends FiguraGeometrica implements ICollider {
    /** Referência à transformação do objecto associado */
    protected ITransform transform;

    /**
     * Cria um novo colisor associado a uma transformação.
     * @param transform Transformação do objecto proprietário
     */
    public Collider(ITransform transform) {
        this.transform = transform;
    }

    /**
     * Obtém o centroide do colisor.
     * Por defeito, retorna a posição da transformação.
     * @return Posição central do colisor
     */
    @Override
    public Ponto centroid() {
        return transform.position();
    }

    /**
     * Verifica colisão com outro colisor.
     * Delega para métodos específicos baseados no tipo do colisor.
     * @param other Colisor com o qual testar colisão
     * @return true se houver colisão, false caso contrário
     */
    @Override
    public boolean collidesWith(ICollider other)
    {
        if (other instanceof Circulo c)
        {
            return collideWith(c);
        }
        else if (other instanceof Poligono p)
        {
            return collideWith(p);
        }
        return false;
    }

    /**
     * Método abstracto para detecção de colisão com círculos.
     * @param c Círculo com o qual testar colisão
     * @return true se houver colisão
     */
    protected abstract boolean collideWith(Circulo c);

    /**
     * Método abstracto para detecção de colisão com polígonos.
     * @param p Polígono com o qual testar colisão
     * @return true se houver colisão
     */
    protected abstract boolean collideWith(Poligono p);

    /**
     * Representação textual do colisor.
     * @return String descrevendo o colisor
     */
    @Override
    public abstract String toString();

    /**
     * Actualiza o estado do colisor.
     * Deve ser implementado pelas subclasses.
     */
    public abstract void update();
}