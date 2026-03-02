import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Objects;

/**
 * Classe responsável pela reprodução de música de fundo do jogo.
 * Permite iniciar música a partir de um ficheiro e controlar o volume.
 * @author PL4 grupo 5
 * @version 25/05/2025
 */
public final class BackgroundMusic {
    private static Clip clip;

    /**
     * Inicia a reprodução de música de fundo a partir de um ficheiro.
     * Se já estiver a tocar música, não faz nada.
     * @param path Caminho para o ficheiro de áudio
     */
    public static void startFromFile(String path) {
        if (clip != null) return;

        try (BufferedInputStream buf =
                     new BufferedInputStream(new FileInputStream(path))) {
            AudioInputStream ais = AudioSystem.getAudioInputStream(buf);
            clip = AudioSystem.getClip();
            clip.open(ais);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Define o volume da música de fundo.
     * @param linearVolume Volume linear entre 0.0001 e 1.0
     */
    public static void setVolume(float linearVolume)
    {
        if (clip == null) return;
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        linearVolume = Math.max(0.0001f, Math.min(1f, linearVolume));
        float dB = 20f * (float) Math.log10(linearVolume);

        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        gain.setValue(dB);
    }

    /**
     * Construtor privado para impedir instanciação.
     */
    private BackgroundMusic() {}
}