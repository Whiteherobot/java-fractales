package fractales.modelo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Shape;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FractalesTest {

    private static final Rectangle2D AREA = new Rectangle2D.Double(0, 0, 600, 600);

    /** Área de un polígono por la fórmula del zapato (shoelace). */
    private static double area(Shape forma) {
        List<double[]> v = new ArrayList<>();
        double[] c = new double[6];
        for (PathIterator it = forma.getPathIterator(null); !it.isDone(); it.next()) {
            int tipo = it.currentSegment(c);
            if (tipo == PathIterator.SEG_MOVETO || tipo == PathIterator.SEG_LINETO) {
                v.add(new double[] {c[0], c[1]});
            }
        }
        double suma = 0;
        for (int i = 0; i < v.size(); i++) {
            double[] p = v.get(i);
            double[] q = v.get((i + 1) % v.size());
            suma += p[0] * q[1] - q[0] * p[1];
        }
        return Math.abs(suma) / 2;
    }

    private static int vertices(Shape forma) {
        int n = 0;
        double[] c = new double[6];
        for (PathIterator it = forma.getPathIterator(null); !it.isDone(); it.next()) {
            if (it.currentSegment(c) != PathIterator.SEG_CLOSE) {
                n++;
            }
        }
        return n;
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "1, 3", "4, 81", "8, 6561"})
    void sierpinskiTiene3ElevadoANTriangulos(int nivel, int esperados) {
        assertEquals(esperados, new Sierpinski().generar(AREA, nivel).size());
    }

    @Test
    void sierpinskiPierdeUnCuartoDelAreaPorNivel() {
        Sierpinski s = new Sierpinski();
        double inicial = area(s.generar(AREA, 0).get(0));
        double nivel3 = s.generar(AREA, 3).stream().mapToDouble(FractalesTest::area).sum();
        assertEquals(inicial * Math.pow(0.75, 3), nivel3, 1e-6);
    }

    @Test
    void elCopoDeKochCreceHaciaAfuera() {
        CopoKoch k = new CopoKoch();
        Shape nivel0 = k.generar(AREA, 0).get(0);
        Shape nivel1 = k.generar(AREA, 1).get(0);
        assertEquals(3, vertices(nivel0));
        assertEquals(12, vertices(nivel1));
        assertEquals(3 * 4 * 4 * 4, vertices(k.generar(AREA, 3).get(0)));
        // Cada pico agrega un triángulo de 1/9 del área: 3 picos → área × 4/3.
        assertEquals(area(nivel0) * 4 / 3, area(nivel1), 1e-6);
    }

    @Test
    void lasFigurasQuedanDentroDelArea() {
        for (Fractal f : List.of(new Sierpinski(), new CopoKoch(), new ArbolFractal())) {
            Rectangle2D caja = null;
            for (Shape s : f.generar(AREA, 4)) {
                caja = caja == null ? s.getBounds2D() : caja.createUnion(s.getBounds2D());
            }
            assertTrue(caja.getMinY() >= -1e-6 && caja.getMaxY() <= 600 + 1e-6, f.nombre());
            assertTrue(caja.getMinX() >= -1e-6 && caja.getMaxX() <= 600 + 1e-6, f.nombre());
        }
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "1, 3", "5, 63", "12, 8191"})
    void elArbolTiene2ElevadoAN1Menos1Ramas(int nivel, int ramas) {
        assertEquals(ramas, new ArbolFractal().generar(AREA, nivel).size());
    }

    @Test
    void rechazaProfundidadesFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> new CopoKoch().generar(AREA, 7));
        assertThrows(IllegalArgumentException.class, () -> new Sierpinski().generar(AREA, -1));
    }

    @Test
    void describeLoQueSeDibuja() {
        assertEquals("27 triángulos · cubren el 42.2 % del triángulo original",
                new Sierpinski().detalle(3).replace(',', '.'));
        assertTrue(new CopoKoch().detalle(2).startsWith("48 lados"));
        assertTrue(new ArbolFractal().detalle(3).startsWith("15 ramas"));
    }
}
