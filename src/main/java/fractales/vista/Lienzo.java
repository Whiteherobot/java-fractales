package fractales.vista;

import fractales.modelo.Fractal;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/**
 * Dibuja el fractal elegido, centrado y con margen, en la profundidad indicada.
 */
class Lienzo extends JPanel {

    private static final int MARGEN = 24;

    private Fractal fractal;
    private int profundidad;
    private Color color;

    Lienzo(Fractal fractal, int profundidad, Color color) {
        this.fractal = fractal;
        this.profundidad = profundidad;
        this.color = color;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(720, 560));
    }

    void mostrar(Fractal nuevo, int nuevaProfundidad, Color nuevoColor) {
        fractal = nuevo;
        profundidad = nuevaProfundidad;
        color = nuevoColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        pintar(g2, getWidth(), getHeight());
        g2.dispose();
    }

    private void pintar(Graphics2D g2, int ancho, int alto) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        Rectangle2D area = new Rectangle2D.Double(MARGEN, MARGEN, ancho - 2.0 * MARGEN, alto - 2.0 * MARGEN);
        if (area.getWidth() <= 0 || area.getHeight() <= 0) {
            return;
        }
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Shape forma : fractal.generar(area, profundidad)) {
            if (fractal.relleno()) {
                g2.fill(forma);
            } else {
                g2.draw(forma);
            }
        }
    }

    /** Imagen con fondo blanco, para exportar. */
    BufferedImage renderizar(int ancho, int alto) {
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = imagen.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, ancho, alto);
        pintar(g2, ancho, alto);
        g2.dispose();
        return imagen;
    }
}
