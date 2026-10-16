package fractales.modelo;

import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Copo de nieve de Koch: se parte de un triángulo equilátero y en cada nivel
 * cada lado se reemplaza por cuatro, levantando un pico hacia afuera en el
 * tercio central. El perímetro crece 4/3 por nivel; el área tiende a 8/5 de la inicial.
 */
public class CopoKoch implements Fractal {

    private static final double COS_60 = 0.5;
    private static final double SEN_60 = Math.sqrt(3) / 2;

    @Override
    public String nombre() {
        return "Copo de nieve de Koch";
    }

    @Override
    public int profundidadMaxima() {
        return 6;
    }

    @Override
    public boolean relleno() {
        return true;
    }

    @Override
    public List<Shape> generar(Rectangle2D area, int profundidad) {
        validar(profundidad);
        // El copo mide "lado" de ancho y 2·lado/√3 de alto, centrado en el centro del triángulo.
        double lado = Math.min(area.getWidth(), area.getHeight() * SEN_60);
        double radio = lado / Math.sqrt(3);
        double cx = area.getCenterX();
        double cy = area.getCenterY();

        // Vértices en sentido horario en pantalla (y hacia abajo): arriba, abajo-derecha, abajo-izquierda.
        List<Point2D> puntos = new ArrayList<>(List.of(
                new Point2D.Double(cx, cy - radio),
                new Point2D.Double(cx + lado / 2, cy + radio / 2),
                new Point2D.Double(cx - lado / 2, cy + radio / 2)));
        for (int i = 0; i < profundidad; i++) {
            puntos = refinar(puntos);
        }

        Path2D copo = new Path2D.Double();
        copo.moveTo(puntos.get(0).getX(), puntos.get(0).getY());
        for (int i = 1; i < puntos.size(); i++) {
            copo.lineTo(puntos.get(i).getX(), puntos.get(i).getY());
        }
        copo.closePath();
        return List.of(copo);
    }

    /** Cada lado p→q pasa a ser p→a→pico→b, con a y b en los tercios. */
    private static List<Point2D> refinar(List<Point2D> puntos) {
        List<Point2D> nuevos = new ArrayList<>(puntos.size() * 4);
        for (int i = 0; i < puntos.size(); i++) {
            Point2D p = puntos.get(i);
            Point2D q = puntos.get((i + 1) % puntos.size());
            double dx = (q.getX() - p.getX()) / 3;
            double dy = (q.getY() - p.getY()) / 3;
            Point2D a = new Point2D.Double(p.getX() + dx, p.getY() + dy);
            Point2D b = new Point2D.Double(p.getX() + 2 * dx, p.getY() + 2 * dy);
            // Girar el tercio central -60° lo saca hacia afuera cuando el recorrido es horario en pantalla.
            Point2D pico = new Point2D.Double(
                    a.getX() + dx * COS_60 + dy * SEN_60,
                    a.getY() - dx * SEN_60 + dy * COS_60);
            nuevos.add(p);
            nuevos.add(a);
            nuevos.add(pico);
            nuevos.add(b);
        }
        return nuevos;
    }

    @Override
    public String detalle(int profundidad) {
        long lados = 3 * Math.round(Math.pow(4, profundidad));
        return String.format("%,d lados · perímetro ×%.2f respecto del triángulo", lados, Math.pow(4.0 / 3, profundidad));
    }

    @Override
    public String toString() {
        return nombre();
    }
}
