import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Controles extends KeyAdapter {
    private Personaje personaje;
    private Sonido sonido;

    public Controles(Personaje personaje, Sonido sonido) {
        this.personaje = personaje;
        this.sonido = sonido;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (personaje == null) return; 
        int tecla = e.getKeyCode();

        switch (tecla) {
            case KeyEvent.VK_UP : 
                personaje.mover("arriba");
                sonido.reproducirSonido("correr");
            break;
            case KeyEvent.VK_DOWN : 
                personaje.mover("abajo");
                sonido.reproducirSonido("correr");
             break;
            case KeyEvent.VK_LEFT : 
                personaje.mover("izquierda");
                sonido.reproducirSonido("correr");
             break;
            case KeyEvent.VK_RIGHT : 
                personaje.mover("derecha");
                sonido.reproducirSonido("correr");
             break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        
    }

    public void setPersonaje(Personaje personaje) {
        this.personaje = personaje;
    }
}