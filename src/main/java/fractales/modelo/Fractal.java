package fractales.modelo;

import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.util.List;

/**
 * Figura que se construye repitiendo la misma regla en cada nivel de profundidad.
 */
public interface Fractal {

    String nombre();

    int profundidadMaxima();

    /** Formas que componen el fractal en esa profundidad, ajustadas y centradas en el área. */
    List<Shape> generar(Rectangle2D area, int profundidad);

    /** Si las formas se rellenan (polígonos) o solo se trazan (líneas). */
    boolean relleno();

    /** Descripción de lo que se dibuja en esa profundidad, por ejemplo "27 triángulos". */
    String detalle(int profundidad);

    default void validar(int profundidad) {
        if (profundidad < 0 || profundidad > profundidadMaxima()) {
            throw new IllegalArgumentException("La profundidad debe estar entre 0 y " + profundidadMaxima());
        }
    }
}
