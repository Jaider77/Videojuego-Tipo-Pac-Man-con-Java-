import javax.sound.sampled.Clip;

public class Sonido {
    
    public Sonido() {
        // La carga se realiza ahora en AssetManager.cargarRecursos()
    }
    
    /**
     * Reproduce un sonido desde el inicio.
     */
    public void reproducirSonido(String pista) {
        Clip clip = AssetManager.getSonido(pista);
        if (clip != null) {
            try {
                 clip.stop(); // Por si acaso sigue reproduciendo
                 clip.setFramePosition(0);
                 clip.start();
            } catch (Exception e) {
                 System.err.println("Error al iniciar clip de sonido: " + e.getMessage());
            }
        }
    }
    
    /**
     * Reproduce un sonido en loop continuo.
     */
    public void loopSonido(String name) {
        Clip clip = AssetManager.getSonido(name);
        if (clip != null) {
            try {
                clip.setFramePosition(0);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (Exception e) {
                System.err.println("Error al poner en loop el clip: " + e.getMessage());
            }
        } else {
            System.out.println("Sonido no encontrado: " + name);
        }
    }
    
    /**
     * Detiene un sonido.
     */
    public void detenerSonido(String name) {
        Clip clip = AssetManager.getSonido(name);
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }
}