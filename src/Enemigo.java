import java.awt.*;
import java.util.Random;

public class Enemigo {
    private int fila, columna;
    private int x, y;
    private final int tamañoCelda;
    private final int[][] laberinto;
    private Color color; 
    private final Random random;
    
    private String orientacion = "derecha"; 
    private final Image imagenEnemigo; 
    
    private int contadorMovimiento = 0; // Controla la velocidad
    private final int velocidad;       // Frames a esperar antes de moverse
    private final TipoIA tipoIA;

    private static final int ANCHO = 20; 
    private static final int ALTO = 20;  

    public enum TipoIA {
        PERSEGUIDOR, 
        PATRULLERO,  
        CAZADOR      
    }

    public Enemigo(int fila, int columna, int tamañoCelda, int[][] laberinto, Color color, TipoIA tipoIA) {
        this.fila = fila;
        this.columna = columna;
        this.tamañoCelda = tamañoCelda;
        this.laberinto = laberinto;
        this.color = color;
        this.tipoIA = tipoIA;
        this.random = new Random();

        this.x = columna * tamañoCelda;
        this.y = fila * tamañoCelda;
        
        // Carga la imagen animada
        this.imagenEnemigo = AssetManager.getImagen("enemigo_animado");

        // Definición de velocidad (cuanto menor, más rápido)
        switch(tipoIA) {
            case PERSEGUIDOR:
                this.velocidad = 10; 
                break;
            case PATRULLERO:
                this.velocidad = 25; 
                break;
            case CAZADOR:
                this.velocidad = 15; 
                break;
            default:
                this.velocidad = 20;
        }
    }

    public void actualizar(Personaje personaje) {
        // Control de Velocidad
        contadorMovimiento++;
        if (contadorMovimiento < velocidad) {
            return; 
        }
        contadorMovimiento = 0; 
        
        int nuevaFila = fila;
        int nuevaColumna = columna;

        // --- Lógica de Movimiento (IA) ---
        // (Se mantiene la lógica de IA anterior para controlar el movimiento)
        switch (tipoIA) {
            case PERSEGUIDOR:
                if (Math.abs(personaje.getFila() - fila) > Math.abs(personaje.getColumna() - columna)) {
                    if (personaje.getFila() < fila && puedeMover(fila - 1, columna)) {
                        nuevaFila--;
                    } else if (personaje.getFila() > fila && puedeMover(fila + 1, columna)) {
                        nuevaFila++;
                    }
                } else {
                    if (personaje.getColumna() < columna && puedeMover(fila, columna - 1)) {
                        nuevaColumna--;
                    } else if (personaje.getColumna() > columna && puedeMover(fila, columna + 1)) {
                        nuevaColumna++;
                    }
                }
                break;
            
            case PATRULLERO:
                int direccion = random.nextInt(4); 
                int tempFila = fila;
                int tempCol = columna;

                switch (direccion) {
                    case 0: tempFila--; break; 
                    case 1: tempFila++; break; 
                    case 2: tempCol--; break; 
                    case 3: tempCol++; break; 
                }

                if (puedeMover(tempFila, tempCol)) {
                    nuevaFila = tempFila;
                    nuevaColumna = tempCol;
                }
                break;

            case CAZADOR:
                if (random.nextDouble() < 0.7) {
                    if (personaje.getFila() < fila && puedeMover(fila - 1, columna)) {
                        nuevaFila--;
                    } else if (personaje.getFila() > fila && puedeMover(fila + 1, columna)) {
                        nuevaFila++;
                    } else if (personaje.getColumna() < columna && puedeMover(fila, columna - 1)) {
                        nuevaColumna--;
                    } else if (personaje.getColumna() > columna && puedeMover(fila, columna + 1)) {
                        nuevaColumna++;
                    }
                } else {
                    int dir = random.nextInt(4);
                    int tFila = fila;
                    int tCol = columna;

                    switch (dir) {
                        case 0: tFila--; break; 
                        case 1: tFila++; break; 
                        case 2: tCol--; break; 
                        case 3: tCol++; break; 
                    }

                    if (puedeMover(tFila, tCol)) {
                        nuevaFila = tFila;
                        nuevaColumna = tCol;
                    }
                }
                break;
        }

        // Actualizar posición y orientación
        if (nuevaFila != fila || nuevaColumna != columna) {
            if (nuevaColumna < columna) {
                orientacion = "izquierda";
            } else if (nuevaColumna > columna) {
                orientacion = "derecha";
            }
            
            fila = nuevaFila;
            columna = nuevaColumna;
            x = columna * tamañoCelda;
            y = fila * tamañoCelda;
        }
    }

    private boolean puedeMover(int r, int c) {
        if (r < 0 || r >= laberinto.length || c < 0 || c >= laberinto[0].length) {
            return false;
        }
        return laberinto[r][c] != Laberinto.MURO; 
    }

    public Rectangle getRectangulo() {
        int padding = 2; 
        return new Rectangle(x + padding, y + padding, ANCHO - padding * 2, ALTO - padding * 2);
    }

    public boolean colisionaCon(Personaje personaje) {
        return getRectangulo().intersects(personaje.getRectangulo());
    }
    
    // --- Dibujar con el GIF y el giro ---
    public void dibujar(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create(); 

        if (imagenEnemigo == null) {
            g2d.setColor(color);
            g2d.fillRect(x, y, ANCHO, ALTO);
            g2d.dispose();
            return;
        }
        
        if (orientacion.equals("izquierda")) {
            g2d.translate(x + ANCHO, y); 
            g2d.scale(-1, 1);             
            g2d.drawImage(imagenEnemigo, 0, 0, ANCHO, ALTO, null); 
        } else {
            g2d.drawImage(imagenEnemigo, x, y, ANCHO, ALTO, null);
        }
        
        g2d.dispose(); 
    }
    
    // Método necesario para Juego.java para el modo asustado
    public void setColor(Color color) {
        this.color = color;
    }
}