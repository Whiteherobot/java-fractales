package fractales.modelo;

import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Triángulo de Sierpinski: cada triángulo se reemplaza por los tres de sus
 * esquinas, uniendo los puntos medios de los lados. En el nivel n hay 3ⁿ.
 */
public class Sierpinski implements Fractal {

    private static final double ALTO_POR_LADO = Math.sqrt(3) / 2;

    @Override
    public String nombre() {
        return "Triángulo de Sierpinski";
    }

    @Override
    public int profundidadMaxima() {
        return 8;
    }

    @Override
    public boolean relleno() {
        return true;
    }

    @Override
    public List<Shape> generar(Rectangle2D area, int profundidad) {
        validar(profundidad);
        double lado = Math.min(area.getWidth(), area.getHeight() / ALTO_POR_LADO);
        double alto = lado * ALTO_POR_LADO;
        double base = area.getCenterY() + alto / 2;
        Point2D izquierda = new Point2D.Double(area.getCenterX() - lado / 2, base);
        Point2D derecha = new Point2D.Double(area.getCenterX() + lado / 2, base);
        Point2D arriba = new Point2D.Double(area.getCenterX(), base - alto);

        List<Shape> triangulos = new ArrayList<>();
        dividir(izquierda, derecha, arriba, profundidad, triangulos);
        return triangulos;
    }

    private void dividir(Point2D a, Point2D b, Point2D c, int nivel, List<Shape> salida) {
        if (nivel == 0) {
            Path2D t = new Path2D.Double();
            t.moveTo(a.getX(), a.getY());
            t.lineTo(b.getX(), b.getY());
            t.lineTo(c.getX(), c.getY());
            t.closePath();
            salida.add(t);
            return;
        }
        Point2D ab = medio(a, b);
        Point2D bc = medio(b, c);
        Point2D ca = medio(c, a);
        dividir(a, ab, ca, nivel - 1, salida);
        dividir(ab, b, bc, nivel - 1, salida);
        dividir(ca, bc, c, nivel - 1, salida);
    }

    private static Point2D medio(Point2D p, Point2D q) {
        return new Point2D.Double((p.getX() + q.getX()) / 2, (p.getY() + q.getY()) / 2);
    }

    @Override
    public String detalle(int profundidad) {
        long triangulos = Math.round(Math.pow(3, profundidad));
        double area = Math.pow(0.75, profundidad) * 100;
        return String.format("%,d triángulos · cubren el %.1f %% del triángulo original", triangulos, area);
    }

    @Override
    public String toString() {
        return nombre();
    }
}
