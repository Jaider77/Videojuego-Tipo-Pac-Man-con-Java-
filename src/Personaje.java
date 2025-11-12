import java.awt.*;

public class Personaje {
    private int fila, columna;
    private int x, y;
    private final int tamañoCelda;
    private final Image imagen;
    private String orientacion = "derecha"; 

    private int puntuacion = 0;
    private boolean mover = false;
    private String direccion;
    private boolean velocidadAumentada = false;

    private final int[][] laberinto;
    
    private static final int ANCHO = 20;
    private static final int ALTO = 20;

    // Se asume que el Personaje ahora usa AssetManager, como en la versión con defensa
    public Personaje(int fila, int columna, int tamañoCelda, int[][] laberinto) {
        this.fila = fila;
        this.columna = columna;
        this.tamañoCelda = tamañoCelda;
        this.laberinto = laberinto;

        this.x = columna * tamañoCelda;
        this.y = fila * tamañoCelda;
         
        this.imagen = AssetManager.getImagen("personaje_animado"); 
    }
    
    public void mover(String direccion) {
        this.mover = true;
        this.direccion = direccion;
        
        if (direccion.equals("izquierda")) {
            this.orientacion = "izquierda";
        } else if (direccion.equals("derecha")) {
            this.orientacion = "derecha";
        }
    }

    public enum EventoColision {
        NADA,
        PARED,
        ITEM_COMIDO
    }

    public EventoColision actualizar() {
        if (!mover) return EventoColision.NADA;

        int nuevaFila = fila;
        int nuevaColumna = columna;

        switch (direccion) {
            case "arriba": nuevaFila--; break;
            case "abajo": nuevaFila++; break;
            case "izquierda": nuevaColumna--; break;
            case "derecha": nuevaColumna++; break;
        }
        
        mover = false; 

        if (nuevaFila >= 0 && nuevaFila < laberinto.length &&
            nuevaColumna >= 0 && nuevaColumna < laberinto[0].length) {
            
            int celda = laberinto[nuevaFila][nuevaColumna];

            if (celda == Laberinto.MURO) { return EventoColision.PARED; }
            
            fila = nuevaFila;
            columna = nuevaColumna;
            x = columna * tamañoCelda;
            y = fila * tamañoCelda;
            
            // Lógica de movimiento extra por velocidad aumentada: intentar avanzar una celda más
            if (velocidadAumentada) {
                int segundaFila = nuevaFila;
                int segundaColumna = nuevaColumna;
                switch (direccion) {
                    case "arriba": segundaFila--; break;
                    case "abajo": segundaFila++; break;
                    case "izquierda": segundaColumna--; break;
                    case "derecha": segundaColumna++; break;
                }

                if (segundaFila >= 0 && segundaFila < laberinto.length &&
                    segundaColumna >= 0 && segundaColumna < laberinto[0].length) {
                    int celda2 = laberinto[segundaFila][segundaColumna];
                    if (celda2 != Laberinto.MURO) {
                        // mover una celda adicional
                        fila = segundaFila;
                        columna = segundaColumna;
                        x = columna * tamañoCelda;
                        y = fila * tamañoCelda;

                        if (celda2 == Laberinto.ITEM) {
                            laberinto[segundaFila][segundaColumna] = Laberinto.CAMINO;
                            return EventoColision.ITEM_COMIDO;
                        }
                    }
                }
            }

            if (celda == Laberinto.ITEM) {
                laberinto[nuevaFila][nuevaColumna] = Laberinto.CAMINO;
                return EventoColision.ITEM_COMIDO;
            }
            
            return EventoColision.NADA; 
        }

        return EventoColision.PARED;
    }
    
     public void dibujar(Graphics g) {
        if (imagen == null) {
            g.setColor(Color.ORANGE);
            g.fillRect(x, y, ANCHO, ALTO);
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create(); 
        
        if (orientacion.equals("izquierda")) {
            g2d.translate(x + ANCHO, y); 
            g2d.scale(-1, 1);             
            g2d.drawImage(imagen, 0, 0, ANCHO, ALTO, null); 
        } else {
            g2d.drawImage(imagen, x, y, ANCHO, ALTO, null);
        }
        
        g2d.dispose(); 
    }

    public Rectangle getRectangulo() {
        return new Rectangle(x, y, ANCHO, ALTO);
    }
    
    public void incrementarPuntuacion() {
        this.puntuacion++;
    }

    // --- Getters y Setters necesarios para el juego ---
    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    public int getPosX() { return x; }
    public int getPosY() { return y; }
    public int getPuntuacion() { return puntuacion; }
    public void setVelocidadAumentada(boolean aumentada) { this.velocidadAumentada = aumentada; }
}