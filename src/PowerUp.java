import java.awt.*;

public class PowerUp {
    private int x, y;
    private final int tamañoCelda;
    private Image imagen;
    private final TipoPowerUp tipo;
    private boolean activo = true;
    private int animacion = 0;

    public enum TipoPowerUp {
        GOMITA,      
        CHOCOLATE,   
        PALETA       
    }

    public PowerUp(int fila, int columna, int tamañoCelda, TipoPowerUp tipo) {
        this.tamañoCelda = tamañoCelda;
        this.tipo = tipo;

        this.x = columna * tamañoCelda;
        this.y = fila * tamañoCelda;

        String nombreImagen;
        switch (tipo) {
            case GOMITA: nombreImagen = "gomita"; break;
            case CHOCOLATE: nombreImagen = "chocolate"; break;
            case PALETA: nombreImagen = "paleta"; break;
            default: nombreImagen = null;
        }

        if (nombreImagen != null) {
            this.imagen = AssetManager.getImagen(nombreImagen);
        }
    }
    
    public void dibujar(Graphics g) {
        if (!activo) return;

        int size = tamañoCelda;
        int drawX = x;
        int drawY = y;
        
        if (imagen != null) {
            g.drawImage(imagen, drawX, drawY, size, size, null);
            
            if (tipo == TipoPowerUp.GOMITA) {
                Graphics2D g2d = (Graphics2D) g.create();
                int alfa = (int) (100 + Math.sin(animacion * 0.1) * 50); 
                g2d.setColor(new Color(255, 255, 0, alfa));
                g2d.fillOval(drawX + size/4, drawY + size/4, size/2, size/2);
                g2d.dispose();
            }
            
        } else {
            // Fallback de dibujo si la imagen falla
            Color colorPredeterminado = Color.GRAY;
            switch(tipo){
                case GOMITA: colorPredeterminado = Color.BLUE; break;
                case CHOCOLATE: colorPredeterminado = new Color(139, 69, 19); break;
                case PALETA: colorPredeterminado = Color.PINK; break;
            }
            
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2d.setColor(new Color(255, 255, 255, 80));
            g2d.fillOval(drawX - 2, drawY - 2, size + 4, size + 4);

            g2d.setColor(colorPredeterminado);
            g2d.fillOval(drawX, drawY, size, size);

            g2d.setColor(Color.WHITE);
            g2d.fillOval(drawX + size / 3, drawY + size / 4, Math.max(2, size / 4), Math.max(2, size / 4));
            g2d.dispose();
        }
        
        animacion++; 
    }
    
    public boolean colisionaCon(Personaje personaje) {
        if (!activo) return false;

        Rectangle rect = new Rectangle(x, y, tamañoCelda, tamañoCelda);
        Rectangle rPersonaje = personaje.getRectangulo();

        return rect.intersects(rPersonaje);
    }
    
    public void recoger() {
        this.activo = false;
    }
    
    public boolean isActivo() {
        return activo;
    }
    
    public TipoPowerUp getTipo() {
        return tipo;
    }
}