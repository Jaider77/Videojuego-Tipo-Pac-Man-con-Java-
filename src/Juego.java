import javax.swing.*;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Juego {
    public static final int TAMANO_CELDA = 20;
    private Tablero tablero;
    private Personaje personaje;
    private List<Enemigo> enemigos;
    private List<PowerUp> powerUps;
    private JFrame ventana;
    private Sonido sonido;
    private Laberinto laberinto;
    private Timer timer;
    private boolean enEjecucion = true;
    private Controles controles;
    
    private int nivel = 1;
    private int vidas = 3;
    private int puntosRequeridos = 0;
    
    private boolean enemigosAsustados = false;
    private Timer timerChocolate;

    public Juego() {
        AssetManager.cargarRecursos(); 
        
        sonido = new Sonido();
        laberinto = new Laberinto();
        enemigos = new ArrayList<>();
        powerUps = new ArrayList<>(); 
        
        tablero = new Tablero(800, 400); // Ajusta tamaño si es necesario
        ventana = new JFrame();
        
        configurarVentana();
        inicializarJuego();
        
        controles = new Controles(personaje, sonido); 
        tablero.addKeyListener(controles);
        tablero.setFocusable(true);
        tablero.requestFocusInWindow();
        
        timer = new Timer(16, e -> actualizar()); // 16ms ~= 60 FPS
        timer.start();
    }
    
    private void configurarVentana() {
        ventana.setTitle("Laberinto - Nivel " + nivel);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setResizable(false);
        ventana.add(tablero);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }
    
    private void inicializarJuego() {
        int[][] mapa = laberinto.getLaberinto(nivel);
        if (mapa == null) {
            JOptionPane.showMessageDialog(null, "No se encontraron mapas.", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        tablero.setlaberinto(mapa);
        tablero.setNivel(nivel);
        tablero.setVidas(vidas);
        
        // Creación del Personaje
        personaje = new Personaje(1, 1, 20, mapa); 
        tablero.setPersonaje(personaje);
        
        contarPuntosNivel(mapa);
        crearPowerUps(mapa);
        crearEnemigos(mapa);
        tablero.setEnemigos(enemigos);
        tablero.setPowerUps(powerUps);
        
        if (controles != null) {
             controles.setPersonaje(personaje);
        }
        
        enemigosAsustados = false;
        enEjecucion = true;
        
        sonido.loopSonido("juego");
    }

    private void actualizar() {
        if (!enEjecucion) return;

        actualizarLogicaJuego();
        tablero.repaint();
    }

    private void actualizarLogicaJuego() {
        // 1. Mover personaje
        Personaje.EventoColision evento = personaje.actualizar();
        
        if (evento == Personaje.EventoColision.ITEM_COMIDO) {
            sonido.reproducirSonido("recoger");
            personaje.incrementarPuntuacion(); 
        }
        
        tablero.setPuntuacion(personaje.getPuntuacion());

        // 2. Colisión con PowerUps
        PowerUp powerUpRecogido = null;
        for (PowerUp pu : powerUps) {
            if (pu.colisionaCon(personaje)) {
                powerUpRecogido = pu;
                break;
            }
        }
        
        if (powerUpRecogido != null) {
            powerUps.remove(powerUpRecogido);
            sonido.reproducirSonido("recoger");
            
            switch (powerUpRecogido.getTipo()) {
                case GOMITA:
                    enemigosAsustados = true;
                    break;
                case CHOCOLATE:
                    // Activar velocidad aumentada en el personaje por 5 segundos
                    if (personaje != null) {
                        personaje.setVelocidadAumentada(true);
                        // cancelar timer previo si existe
                        if (timerChocolate != null && timerChocolate.isRunning()) {
                            timerChocolate.stop();
                        }
                        timerChocolate = new Timer(5000, ev -> {
                            personaje.setVelocidadAumentada(false);
                            timerChocolate.stop();
                        });
                        timerChocolate.setRepeats(false);
                        timerChocolate.start();
                    }
                    break;
                case PALETA:
                    // Lógica original de la paleta (ej. desbloquear algo, si no, no hace nada)
                    break;
            }
        }
        
        // 3. Colisión con Enemigos (Sin defensa)
        for (Enemigo enemigo : enemigos) {
            enemigo.actualizar(personaje); 

            if (enemigo.colisionaCon(personaje)) {
                if (enemigosAsustados) {
                    // Lógica de comer enemigo asustado (si la tienes)
                } else {
                    // Colisión normal (perder vida)
                    perderVida();
                    return;
                }
            }
        }
        
        // 4. Verificar victoria de nivel
        if (personaje.getPuntuacion() >= puntosRequeridos) {
            completarNivel();
        }
    }
    
    // ... (El resto de métodos: contarPuntosNivel, crearPowerUps, crearEnemigos, perderVida, etc.) ...
    private void contarPuntosNivel(int[][] mapa) {
        // Cuenta la cantidad de ITEMS (puntos) en el mapa y establece
        // los puntos requeridos para completar el nivel.
        if (mapa == null) {
            puntosRequeridos = 0;
            return;
        }

        int contador = 0;
        for (int i = 0; i < mapa.length; i++) {
            for (int j = 0; j < mapa[0].length; j++) {
                if (mapa[i][j] == Laberinto.ITEM) contador++;
            }
        }

        this.puntosRequeridos = contador;
    }
    private void crearPowerUps(int[][] mapa) { 
        powerUps.clear();
        if (mapa == null) return;

        for (int i = 0; i < mapa.length; i++) {
            for (int j = 0; j < mapa[0].length; j++) {
                int celda = mapa[i][j];
                if (celda == Laberinto.POWERUP_GOMITA) {
                    powerUps.add(new PowerUp(i, j, TAMANO_CELDA, PowerUp.TipoPowerUp.GOMITA));
                    mapa[i][j] = Laberinto.CAMINO;
                } else if (celda == Laberinto.POWERUP_CHOCO) {
                    powerUps.add(new PowerUp(i, j, TAMANO_CELDA, PowerUp.TipoPowerUp.CHOCOLATE));
                    mapa[i][j] = Laberinto.CAMINO;
                } else if (celda == Laberinto.POWERUP_PALETA) {
                    powerUps.add(new PowerUp(i, j, TAMANO_CELDA, PowerUp.TipoPowerUp.PALETA));
                    mapa[i][j] = Laberinto.CAMINO;
                }
            }
        }
        // Opcional: duplicar algunos power-ups (ej. chocolate) aleatoriamente para hacerlos más frecuentes
        Random rnd = new Random();
        int extraChocolates = 2; // cambia este número para duplicar más/menos
        List<int[]> candidatos = new ArrayList<>();
        for (int i = 0; i < mapa.length; i++) {
            for (int j = 0; j < mapa[0].length; j++) {
                if (mapa[i][j] == Laberinto.CAMINO) {
                    // evitar la posición inicial
                    if (i == 1 && j == 1) continue;
                    candidatos.add(new int[]{i, j});
                }
            }
        }

        for (int k = 0; k < extraChocolates && !candidatos.isEmpty(); k++) {
            int idx = rnd.nextInt(candidatos.size());
            int[] pos = candidatos.remove(idx);
            powerUps.add(new PowerUp(pos[0], pos[1], TAMANO_CELDA, PowerUp.TipoPowerUp.CHOCOLATE));
        }
    }
    private void crearEnemigos(int[][] mapa) { 
        enemigos.clear();
        if (mapa == null) return;

        List<int[]> candidatos = new ArrayList<>();
        for (int i = 0; i < mapa.length; i++) {
            for (int j = 0; j < mapa[0].length; j++) {
                if (mapa[i][j] == Laberinto.CAMINO) {
                    // Evitar la posición inicial del personaje
                    if (!(i == 1 && j == 1)) candidatos.add(new int[]{i, j});
                }
            }
        }

        Random rnd = new Random();
        int numEnemigos = Math.min(4, Math.max(1, candidatos.size() / 40)); // 1-4 enemigos según tamaño
        for (int k = 0; k < numEnemigos; k++) {
            if (candidatos.isEmpty()) break;
            int idx = rnd.nextInt(candidatos.size());
            int[] pos = candidatos.remove(idx);
            // Color y tipo simple
            Color color = new Color(200, 50 + rnd.nextInt(150), 50 + rnd.nextInt(150));
            Enemigo.TipoIA tipo = Enemigo.TipoIA.PATRULLERO;
            enemigos.add(new Enemigo(pos[0], pos[1], TAMANO_CELDA, mapa, color, tipo));
        }
    }

    private void completarNivel() {
        enEjecucion = false;
        timer.stop();
        sonido.detenerSonido("juego");
        
        // ... (Mensaje de nivel completado) ...
        
        nivel++;
        
        // *** LÓGICA DE VICTORIA FINAL ***
        if (laberinto.getLaberinto(nivel) == null) {
            timer.stop();
            sonido.reproducirSonido("victoria");
            JOptionPane.showMessageDialog(
                ventana,
                "¡FELICIDADES! ¡Has completado todos los laberintos!\nPuntuación final: " + personaje.getPuntuacion(),
                "VICTORIA FINAL",
                JOptionPane.INFORMATION_MESSAGE
            );
            ventana.dispose();
            System.exit(0);
        } else {
            // Carga el siguiente nivel
            vidas++; 
            if (vidas > 5) vidas = 5; 
            ventana.setTitle("Laberinto - Nivel " + nivel);
            inicializarJuego();
            enEjecucion = true;
            timer.start();
        }
    }
    
    private void perderVida() {
        // Reducir vidas y reiniciar el nivel o terminar el juego
        vidas--;
        tablero.setVidas(vidas);
        sonido.reproducirSonido("perder");

        if (vidas <= 0) {
            // Game over
            gameOver();
            return;
        }

        // Reiniciar el mismo nivel: reposicionar personaje y enemigos
        inicializarJuego();
    }
    private void gameOver() {
        enEjecucion = false;
        if (timer != null) timer.stop();
        sonido.detenerSonido("juego");
        JOptionPane.showMessageDialog(ventana,
                "Juego terminado\nPuntuación final: " + (personaje != null ? personaje.getPuntuacion() : 0),
                "GAME OVER",
                JOptionPane.INFORMATION_MESSAGE);
        ventana.dispose();
        System.exit(0);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Juego::new);
    }
}