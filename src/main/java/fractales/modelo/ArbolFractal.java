package fractales.modelo;

import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Árbol fractal: cada rama termina en dos ramas más cortas, abiertas ±25°.
 * En el nivel n hay 2ⁿ⁺¹ − 1 ramas.
 */
public class ArbolFractal implements Fractal {

    static final double APERTURA = Math.toRadians(25);
    static final double REDUCCION = 0.7;

    @Override
    public String nombre() {
        return "Árbol fractal";
    }

    @Override
    public int profundidadMaxima() {
        return 12;
    }

    @Override
    public boolean relleno() {
        return false;
    }

    @Override
    public List<Shape> generar(Rectangle2D area, int profundidad) {
        validar(profundidad);
        // La altura total nunca supera tronco / (1 − 0,7), así que el árbol cabe en el área.
        double tronco = area.getHeight() * (1 - REDUCCION) * 0.95;
        List<Shape> ramas = new ArrayList<>();
        crecer(area.getCenterX(), area.getMaxY(), -Math.PI / 2, tronco, profundidad, ramas);
        return ramas;
    }

    private void crecer(double x, double y, double angulo, double largo, int nivel, List<Shape> salida) {
        double x2 = x + largo * Math.cos(angulo);
        double y2 = y + largo * Math.sin(angulo);
        salida.add(new Line2D.Double(x, y, x2, y2));
        if (nivel > 0) {
            crecer(x2, y2, angulo - APERTURA, largo * REDUCCION, nivel - 1, salida);
            crecer(x2, y2, angulo + APERTURA, largo * REDUCCION, nivel - 1, salida);
        }
    }

    @Override
    public String detalle(int profundidad) {
        long ramas = Math.round(Math.pow(2, profundidad + 1)) - 1;
        return String.format("%,d ramas · cada rama mide el 70 %% de la anterior", ramas);
    }

    @Override
    public String toString() {
        return nombre();
    }
}
