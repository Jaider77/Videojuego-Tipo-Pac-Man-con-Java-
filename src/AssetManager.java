import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
// IMPORTS DE SONIDO
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;


public class AssetManager {
    // --- MAPAS DE RECURSOS ---
    private static final Map<String, Image> IMAGENES = new HashMap<>();
    private static final Map<String, Clip> SONIDOS = new HashMap<>();

    // --- RUTAS DE IMÁGENES (Incluye el personaje, power-ups y el enemigo) ---
    private static final String[][] RUTAS_IMAGENES = {
        {"personaje_animado", "/img/personaje.gif"}, 
        {"personaje_estatico", "/img/personaje.gif"}, 
        {"gomita", "/img/gomita.png"},
        {"chocolate", "/img/chocolate.jpg"},
        {"paleta", "/img/paleta.png"},
        {"enemigo_animado", "/img/enemigo.gif"} 
    };
    
    // --- RUTAS DE SONIDOS ---
    private static final String[][] RUTAS_SONIDOS = {
        {"mover", "/sonido/mover.wav"},      
        {"correr", "/sonido/correr.wav"},
        {"juego", "/sonido/juego.wav"},
        {"saltar", "/sonido/saltar.wav"},
        {"golpe", "/sonido/golpe.wav"},
        {"risa", "/sonido/risa.wav"},
    {"recoger", "/sonido/recoegr.wav"},  
        {"perder", "/sonido/perder.wav"},    
        {"victoria", "/sonido/victoria.wav"} 
    };

    /**
     * Carga todos los recursos del juego.
     * ESTE ES EL METODO QUE DEBE ESTAR COMPLETO.
     */
    public static void cargarRecursos() {
        System.out.println("Cargando recursos...");
        cargarImagenes();
        cargarSonidos(); 
        System.out.println("Carga de recursos finalizada.");
    }
    
    private static void cargarImagenes() {
        for (String[] recurso : RUTAS_IMAGENES) {
            String nombre = recurso[0];
            String ruta = recurso[1];
            try {
                // Usa getClass().getResource() para cargar desde la ruta interna del proyecto (JAR)
                URL url = AssetManager.class.getResource(ruta);
                if (url == null) {
                    // Intentar cargar desde sistema de ficheros (ruta relativa al directorio de trabajo)
                    File f = new File(ruta.startsWith("/") ? ruta.substring(1) : ruta);
                    if (f.exists()) {
                        url = f.toURI().toURL();
                    } else {
                        System.err.println("❌ ERROR: Imagen no encontrada en la ruta (classpath y fs): " + ruta);
                        continue;
                    }
                }

                if (nombre.endsWith("_animado")) {
                    // Carga animada para GIFs (ImageIcon es necesario para que el GIF se mueva)
                    IMAGENES.put(nombre, new ImageIcon(url).getImage());
                } else {
                    // Carga estática para PNGs/JPGs
                    IMAGENES.put(nombre, ImageIO.read(url));
                }
                
            } catch (IOException e) {
                System.err.println("❌ ERROR al cargar imagen " + nombre + " (" + ruta + "): " + e.getMessage());
            }
        }
    }
    
    private static void cargarSonidos() {
        for (String[] recurso : RUTAS_SONIDOS) {
            String nombre = recurso[0];
            String ruta = recurso[1];
            try {
                URL url = AssetManager.class.getResource(ruta);
                if (url == null) {
                    // Intentar desde sistema de ficheros
                    File f = new File(ruta.startsWith("/") ? ruta.substring(1) : ruta);
                    if (f.exists()) {
                        url = f.toURI().toURL();
                    } else {
                        System.err.println("❌ ERROR: Sonido no encontrado en la ruta (classpath y fs): " + ruta);
                        continue;
                    }
                }

                // Cargar el Clip de sonido
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioInput);
                SONIDOS.put(nombre, clip);
                
            } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
                System.err.println(" ERROR al cargar sonido " + nombre + " (" + ruta + "): " + e.getMessage());
            }
        }
    }

    public static Image getImagen(String nombre) {
        return IMAGENES.get(nombre);
    }
    
    public static Clip getSonido(String nombre) {
        return SONIDOS.get(nombre);
    }
}