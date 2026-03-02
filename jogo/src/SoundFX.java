import javax.sound.sampled.*;
import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Classe utilitária para reprodução de efeitos sonoros do jogo.
 * Utiliza um pool de threads para reprodução assíncrona dos sons.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public final class SoundFX {

    /** Pool de threads para reprodução assíncrona de sons */
    private static final ExecutorService pool =
            Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "SoundFX");
                t.setDaemon(true);
                return t;
            });

    /**
     * Reproduz um efeito sonoro a partir de um ficheiro de recursos.
     * A reprodução é feita de forma assíncrona numa thread separada.
     * @param resource Caminho para o ficheiro de som nos recursos (ex: "sfx/jump.wav")
     */
    public static void play(String resource) {
        pool.execute(() -> {
            try (InputStream raw = SoundFX.class
                    .getClassLoader()
                    .getResourceAsStream(resource)) {
                Objects.requireNonNull(raw, "FX não encontrado: " + resource);

                try (AudioInputStream ais = AudioSystem.getAudioInputStream(raw)) {
                    Clip c = AudioSystem.getClip();
                    c.open(ais);
                    c.start();

                    c.addLineListener(ev -> {
                        if (ev.getType() == LineEvent.Type.STOP) {
                            c.close();
                        }
                    });
                }
            } catch (Exception e) {
                System.err.println("Não consegui tocar " + resource);
                e.printStackTrace();
            }
        });
    }

    /**
     * Construtor privado para impedir instanciação.
     */
    private SoundFX() {}
}