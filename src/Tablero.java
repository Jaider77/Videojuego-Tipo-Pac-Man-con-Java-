// ...existing code...
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Tablero extends JPanel {
    private final int ANCHO;
    private final int ALTO;
    private Personaje personaje;
    public int[][] laberinto; // Cambiado a público para acceso desde Juego
    private List<Enemigo> enemigos;
    private List<PowerUp> powerUps;
    private int nivel = 1;
    private int vidas = 3;
    @SuppressWarnings("unused")
    private int puntuacion = 0;
    private Image fondoImagen;

    private List<EfectoParticula> particulas;
    private GameState estadoActual = GameState.JUGANDO;

    public Tablero(int ancho, int alto) {
        this.ANCHO = ancho;
        this.ALTO = alto;
        laberinto = new int[0][0];
        enemigos = new ArrayList<>();
        powerUps = new ArrayList<>();
        particulas = new ArrayList<>();

        // Cargar imagen de fondo (ajusta la ruta si es necesario)
        try {
            fondoImagen = new ImageIcon(getClass().getResource("/img/fondo.jpg")).getImage();
            System.out.println("Fondo cargado exitosamente");
        } catch (Exception e) {
            System.out.println("No se pudo cargar fondo.jpg: " + e.getMessage());
            fondoImagen = null;
        }

        setPreferredSize(new Dimension(ANCHO, ALTO + 40)); // +40 para HUD
        setBackground(new Color(10, 10, 30)); // Azul oscuro
    }

    public void setPersonaje(Personaje personaje) {
        this.personaje = personaje;
    }

    // Ajusta tamaño del panel según el laberinto y forza revalidate/repaint
    public void setlaberinto(int[][] laberinto) {
        this.laberinto = laberinto;
        if (laberinto != null && laberinto.length > 0 && laberinto[0].length > 0) {
            int rows = laberinto.length;
            int cols = laberinto[0].length;
            setPreferredSize(new Dimension(cols * Juego.TAMANO_CELDA, rows * Juego.TAMANO_CELDA + 40));
            revalidate();
        }
        repaint();
    }

    public void setEnemigos(List<Enemigo> enemigos) {
        this.enemigos = (enemigos != null) ? enemigos : new ArrayList<>();
        repaint();
    }

    // Asegura lista no nula y repinta para que los power-ups se muestren
    public void setPowerUps(List<PowerUp> powerUps) {
        this.powerUps = (powerUps != null) ? powerUps : new ArrayList<>();
        repaint();
    }

    public List<PowerUp> getPowerUps() {
        return (powerUps != null) ? powerUps : new ArrayList<>();
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public void agregarEfecto(int x, int y, Color color) {
        for (int i = 0; i < 8; i++) {
            particulas.add(new EfectoParticula(x, y, color));
        }
    }
    
    // *** NUEVO: Para que Juego informe al tablero del estado ***
    public void setEstado(GameState estado) {
        this.estadoActual = estado;
    }

    // *** MODIFICADO: Renombrado de 'actualizar' a 'actualizarEfectos' ***
    public void actualizarEfectos() {
        // Actualizar partículas
        particulas.removeIf(p -> !p.actualizar());
        repaint(); // Repintar es crucial, pero Juego ya lo hace con su timer
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int tile = Juego.TAMANO_CELDA;
        int filas = (laberinto != null && laberinto.length > 0) ? laberinto.length : 0;
        int gridHeight = filas * tile;

        // Dibujar fondo si existe (usar el tamaño del panel para evitar cálculos con laberinto nulo)
        if (fondoImagen != null) {
            g2d.drawImage(fondoImagen, 0, 0, getWidth(), Math.max(gridHeight, getHeight()), null);
        }

        // Dibujar laberinto (semi-transparente si hay fondo)
        dibujarlaberinto(g2d);

        // Dibujar power-ups (comprobar lista nula)
        if (powerUps != null) {
            for (PowerUp powerUp : powerUps) {
                powerUp.dibujar(g2d);
            }
        }

        // Dibujar enemigos
        if (enemigos != null) {
            for (Enemigo enemigo : enemigos) {
                enemigo.dibujar(g2d);
            }
        }

        // Dibujar personaje encima
        if (personaje != null) {
            personaje.dibujar(g2d);
        }

        // Dibujar efectos de partículas
        for (EfectoParticula p : particulas) {
            p.dibujar(g2d);
        }

        // Dibujar HUD (usar gridHeight calculado)
        dibujarHUD(g2d);
        
        // *** NUEVO: Dibujar overlay de pausa si es necesario ***
        if (estadoActual == GameState.PAUSADO) {
            dibujarOverlayPausa(g2d);
        }
    }

    private void dibujarlaberinto(Graphics2D g) {
        if (laberinto == null || laberinto.length == 0) return;

        int tile = Juego.TAMANO_CELDA;
        boolean hayFondo = fondoImagen != null;

        for (int i = 0; i < laberinto.length; i++) {
            for (int j = 0; j < laberinto[0].length; j++) {
                int x = j * tile;
                int y = i * tile;

                int celda = laberinto[i][j];
                if (celda == Laberinto.MURO) {
                    // Textura tipo galleta: fondo marrón/beige
                    int alfa = hayFondo ? 200 : 255;
                    g.setColor(new Color(180, 140, 80, alfa)); // Marrón claro (galleta base)
                    g.fillRect(x, y, tile, tile);
                    
                    // Degradado sutil para profundidad
                    GradientPaint gp = new GradientPaint(
                            x, y, new Color(200, 160, 100, alfa),
                            x + tile, y + tile, new Color(150, 110, 60, alfa)
                    );
                    Paint old = g.getPaint();
                    g.setPaint(gp);
                    g.fillRect(x, y, tile, tile);
                    g.setPaint(old);
                    
                    // Líneas cruzadas (tipo textura de galleta)
                    g.setColor(new Color(140, 100, 40, alfa / 2));
                    g.setStroke(new java.awt.BasicStroke(1));
                    g.drawLine(x, y, x + tile, y + tile);        // Diagonal \
                    g.drawLine(x + tile, y, x, y + tile);        // Diagonal /
                    
                    // Puntos tipo "chips" en la galleta
                    int numChips = tile > 15 ? 3 : 2;
                    for (int c = 0; c < numChips; c++) {
                        int chipX = x + 3 + (c * (tile / numChips)) + (int)(Math.random() * 3);
                        int chipY = y + 3 + (int)(Math.random() * (tile - 6));
                        g.setColor(new Color(100, 60, 20, alfa / 2));
                        g.fillOval(chipX, chipY, 3, 3);
                    }
                    
                    // Borde oscuro para definición
                    g.setColor(new Color(100, 70, 30, alfa));
                    g.setStroke(new java.awt.BasicStroke(1.5f));
                    g.drawRect(x, y, tile - 1, tile - 1);

                } else if (celda == Laberinto.CAMINO) {
                    if (hayFondo) {
                        g.setColor(new Color(20, 20, 40, 100));
                        g.fillRect(x, y, tile, tile);
                    } else {
                        g.setColor(new Color(20, 20, 40));
                        g.fillRect(x, y, tile, tile);
                        g.setColor(new Color(30, 30, 50, 50));
                        g.fillRect(x + tile/2 - 1, y + tile/2 - 1, 2, 2);
                    }

                } else if (celda == Laberinto.ITEM) {
                    if (hayFondo) {
                        g.setColor(new Color(20, 20, 40, 100));
                    } else {
                        g.setColor(new Color(20, 20, 40));
                    }
                    g.fillRect(x, y, tile, tile);

                    g.setColor(new Color(255, 215, 0, 100));
                    int margin = Math.max(2, tile / 6);
                    g.fillOval(x + margin, y + margin, tile - 2 * margin, tile - 2 * margin);

                    g.setColor(Color.YELLOW);
                    g.fillOval(x + margin + 2, y + margin + 2, tile - 2 * margin - 4, tile - 2 * margin - 4);

                } else if (celda >= 3 && celda <= 5) {
                    if (hayFondo) {
                        g.setColor(new Color(20, 20, 40, 100));
                    } else {
                        g.setColor(new Color(20, 20, 40));
                    }
                    g.fillRect(x, y, tile, tile);

                    if (!hayFondo) {
                        g.setColor(new Color(255, 255, 255, 30));
                        g.fillOval(x + tile/4, y + tile/4, tile/2, tile/2);
                    }
                } else {
                    // fallback
                    g.setColor(getBackground());
                    g.fillRect(x, y, tile, tile);
                }
            }
        }
    }
    
    // *** NUEVO: Método para dibujar el overlay de Pausa ***
    private void dibujarOverlayPausa(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150)); // Fondo oscuro semitransparente
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        
        FontMetrics fm = g.getFontMetrics();
        String texto = "PAUSA";
        int x = (getWidth() - fm.stringWidth(texto)) / 2;
        int y = (getHeight() / 2) - (fm.getHeight() / 2) + fm.getAscent();
        
        g.drawString(texto, x, y);
        
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        fm = g.getFontMetrics();
        String texto2 = "Pulsa 'P' para continuar";
        x = (getWidth() - fm.stringWidth(texto2)) / 2;
        y = y + fm.getHeight() + 20;
        g.drawString(texto2, x, y);
    }

    private void dibujarHUD(Graphics2D g) {
        int tile = Juego.TAMANO_CELDA;
        int hudY = (laberinto != null ? laberinto.length * tile : 0) + 5;

        g.setFont(new Font("Arial", Font.BOLD, 16));

        // Puntaje (comprobar método en Personaje)
        int puntos = 0;
        if (personaje != null) {
            try {
                puntos = personaje.getPuntuacion();
            } catch (Throwable t) {
                puntos = 0;
            }
        }

        g.setColor(Color.YELLOW);
        g.drawString("PUNTOS: " + puntos, 10, hudY + 15);

        // Nivel
        g.setColor(Color.CYAN);
        g.drawString("NIVEL: " + nivel, 200, hudY + 15);

        // Vidas (corazones)
        g.setColor(Color.RED);
        for (int i = 0; i < vidas; i++) {
            dibujarCorazon(g, 400 + (i * 30), hudY + 5);
        }

        // Enemigos restantes
        int enemigosCount = (enemigos != null ? enemigos.size() : 0);
        g.setColor(Color.WHITE);
        g.drawString("ENEMIGOS: " + enemigosCount, 550, hudY + 15);
    }

    private void dibujarCorazon(Graphics2D g, int x, int y) {
        g.fillOval(x, y + 3, 8, 8);
        g.fillOval(x + 7, y + 3, 8, 8);
        int[] xPoints = {x + 7, x + 15, x + 7};
        int[] yPoints = {y + 11, y + 5, y + 16};
        g.fillPolygon(xPoints, yPoints, 3);
        int[] xPoints2 = {x + 7, x - 1, x + 7};
        int[] yPoints2 = {y + 11, y + 5, y + 16};
        g.fillPolygon(xPoints2, yPoints2, 3);
    }

    // Clase interna para efectos de partículas
    private class EfectoParticula {
        private double x, y;
        private double velX, velY;
        private int vida;
        private Color color;

        public EfectoParticula(int x, int y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.vida = 30;

            double angulo = Math.random() * 2 * Math.PI;
            double velocidad = Math.random() * 2 + 1;
            this.velX = Math.cos(angulo) * velocidad;
            this.velY = Math.sin(angulo) * velocidad;
        }

        public boolean actualizar() {
            x += velX;
            y += velY;
            velY += 0.1; // Gravedad
            vida--;
            return vida > 0;
        }

        public void dibujar(Graphics2D g) {
            int alpha = (int) ((vida / 30.0) * 255);
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha))));
            g.fillOval((int) x, (int) y, 4, 4);
        }
    }

    public void setPuntuacion(int puntuacion) {
        // Guardar puntuación localmente para el HUD (si no hay personaje disponible)
        this.puntuacion = puntuacion;
        repaint();
    }
}