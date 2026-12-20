package view;

import view.sprites.Sprite;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Lienzo donde se pinta el juego.
 * No conoce el modelo: solo recibe una lista de Sprite (imagen y dónde dibujarla), con posiciones
 * del mundo, y la posición de la cámara.
 */
public class ViewPanel extends Canvas {
    // volatile: lo escribe el hilo de la View (setSprites) y lo lee el hilo que pinta (paint)
    private volatile List<Sprite> sprites;

    // Esquina de arriba a la izquierda de la parte del mundo que se ve
    private volatile int camaraX;
    private volatile int camaraY;
    private BufferedImage fondo;   // se repite como baldosas por todo el mapa
    private volatile int vidas;

    /** Dónde está la cámara; se usa en el siguiente repintado. */
    public void setCamara(int x, int y){
        camaraX = x;
        camaraY = y;
    }

    /** Recibe todo lo que hay que pintar, en orden (lo último queda encima), y pide un repintado. */
    public void setSprites(List<Sprite> sprites){
        this.sprites=sprites;
        repaint();
    }

    /** Pinta con doble buffer: primero todo en una imagen en memoria y luego se vuelca de una vez (sin parpadeo). */
    @Override
    public void paint(Graphics g) {
        // Copia local: si setSprites cambia la lista a mitad, se sigue pintando la que teníamos
        List<Sprite> actuales = sprites;
        // Al arrancar todavía no hay lista, y el lienzo puede medir 0 (new BufferedImage(0, 0, ...) fallaría)
        if (actuales == null || getWidth() == 0 || getHeight() == 0) return;

        // 1. Lienzo en memoria y su pincel
        BufferedImage buffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics gb = buffer.getGraphics();

        // 2. Fondo (borra el frame anterior; sin esto la nave dejaría rastro)
        gb.setColor(Color.BLACK);
        gb.fillRect(0, 0, getWidth(), getHeight());
        // A partir de aquí se pinta en coordenadas del mundo: se resta la cámara
        gb.translate(-camaraX,-camaraY);
        // Solo las baldosas de fondo que se ven, empezando en la primera que asoma
        int ancho = fondo.getWidth();
        int alto = fondo.getHeight();
        for (int x = camaraX-camaraX % ancho; x<camaraX+getWidth(); x += ancho){
            for (int y = camaraY - camaraY % alto; y <camaraY + getHeight(); y += alto){
                gb.drawImage(fondo,x,y,null);
            }
        }

        // 3. Cada objeto: (x, y) es su esquina de arriba a la izquierda y se pinta escalado a size x size
        for (Sprite s: actuales) {
            if (s.imagen() != null) {
                Graphics2D g2 = (Graphics2D) gb;
                AffineTransform original = g2.getTransform();          // guardar cómo estaba el pincel
                int size = s.dinamicObjectSize();
                // Girar el pincel alrededor del centro de lo que se pinta (en grados -> radianes)
                g2.rotate(Math.toRadians(s.dinamicObjectAngulo()),
                        s.dinamicObjectX() + size / 2.0, s.dinamicObjectY() + size / 2.0);
                g2.drawImage(s.imagen(), s.dinamicObjectX(), s.dinamicObjectY(), size, size, null);
                g2.setTransform(original);                             // dejarlo como estaba
            }
        }
        gb.translate(camaraX, camaraY);          // deshace la cámara (el contrario de lo que hiciste arriba)
        gb.setColor(Color.WHITE);
        gb.setFont(new Font("Arial", Font.BOLD, 24));
        gb.drawString("Vidas: " + vidas, 20, 40);
        if (vidas <= 0) {
            gb.setFont(new Font("Arial", Font.BOLD, 72));
            int anchoTexto = gb.getFontMetrics().stringWidth("GAME OVER");
            gb.drawString("GAME OVER", (getWidth() - anchoTexto) / 2, getHeight() / 2);
        }

        gb.dispose();   // soltar el pincel del buffer

        // 4. Volcar a pantalla
        g.drawImage(buffer, 0, 0, null);
    }

    /** Por defecto update() borra el Canvas antes de pintar, lo que provoca parpadeo; aquí se pinta directamente. */
    @Override
    public void update(Graphics g){ paint(g);}

    /** La imagen de fondo ya cargada. */
    public  void setFondo(BufferedImage fondo){
        this.fondo = fondo;
    }

    public void setVidas(int vidas) {
        this.vidas=vidas;
    }
}
