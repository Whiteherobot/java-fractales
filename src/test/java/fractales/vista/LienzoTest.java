package fractales.vista;

import fractales.modelo.ArbolFractal;
import fractales.modelo.Sierpinski;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class LienzoTest {

    @Test
    void pintaElFractalSobreFondoBlanco() {
        Lienzo lienzo = new Lienzo(new Sierpinski(), 0, Color.BLUE);
        BufferedImage img = lienzo.renderizar(400, 400);
        assertEquals(Color.BLUE.getRGB(), img.getRGB(200, 300));   // dentro del triángulo
        assertEquals(Color.WHITE.getRGB(), img.getRGB(5, 5));

        lienzo.mostrar(new Sierpinski(), 1, Color.BLUE);
        // El centro del triángulo queda vacío en el nivel 1 (es el hueco central).
        assertEquals(Color.WHITE.getRGB(), lienzo.renderizar(400, 400).getRGB(200, 250));
    }

    @Test
    void elArbolSeTrazaDesdeAbajo() {
        Lienzo lienzo = new Lienzo(new ArbolFractal(), 3, Color.BLACK);
        BufferedImage img = lienzo.renderizar(400, 400);
        assertNotEquals(Color.WHITE.getRGB(), img.getRGB(200, 370));   // tronco
    }
}
