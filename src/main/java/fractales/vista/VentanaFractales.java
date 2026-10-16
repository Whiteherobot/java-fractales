package fractales.vista;

import fractales.modelo.ArbolFractal;
import fractales.modelo.CopoKoch;
import fractales.modelo.Fractal;
import fractales.modelo.Sierpinski;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;

/**
 * Visor de fractales: se elige el fractal, la profundidad y el color.
 */
public class VentanaFractales extends JFrame {

    final JComboBox<Fractal> fractal = new JComboBox<>(new Fractal[] {
            new Sierpinski(), new CopoKoch(), new ArbolFractal()});
    final JSlider profundidad = new JSlider(0, 8, 4);
    final JButton elegirColor = new JButton("Color…");
    final JPanel muestra = new JPanel();
    final JButton exportar = new JButton("Exportar PNG…");
    final JLabel detalle = new JLabel();
    private Color color = new Color(0x1976D2);
    final Lienzo lienzo;

    public VentanaFractales() {
        super("Fractales");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        lienzo = new Lienzo(actual(), profundidad.getValue(), color);

        profundidad.setMajorTickSpacing(1);
        profundidad.setPaintTicks(true);
        profundidad.setPaintLabels(true);
        profundidad.setSnapToTicks(true);
        profundidad.setPreferredSize(new Dimension(260, profundidad.getPreferredSize().height));
        muestra.setPreferredSize(new Dimension(18, 18));
        muestra.setBackground(color);

        fractal.addActionListener(e -> {
            int maximo = actual().profundidadMaxima();
            profundidad.setMaximum(maximo);
            profundidad.setValue(Math.min(profundidad.getValue(), maximo));
            actualizar();
        });
        profundidad.addChangeListener(e -> actualizar());
        elegirColor.addActionListener(e -> {
            Color nuevo = JColorChooser.showDialog(this, "Color del fractal", color);
            if (nuevo != null) {
                color = nuevo;
                muestra.setBackground(nuevo);
                actualizar();
            }
        });
        exportar.addActionListener(e -> exportar());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 6));
        barra.add(new JLabel("Fractal"));
        barra.add(fractal);
        barra.add(new JLabel("Profundidad"));
        barra.add(profundidad);
        barra.add(muestra);
        barra.add(elegirColor);
        barra.add(exportar);

        detalle.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(barra, BorderLayout.PAGE_START);
        add(lienzo, BorderLayout.CENTER);
        add(detalle, BorderLayout.PAGE_END);
        actualizar();
        pack();
        setLocationRelativeTo(null);
    }

    private Fractal actual() {
        return (Fractal) fractal.getSelectedItem();
    }

    private void actualizar() {
        lienzo.mostrar(actual(), profundidad.getValue(), color);
        detalle.setText("Nivel " + profundidad.getValue() + ": " + actual().detalle(profundidad.getValue()));
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Imagen PNG", "png"));
        selector.setSelectedFile(new File("fractal.png"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".png")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".png");
        }
        try {
            ImageIO.write(lienzo.renderizar(lienzo.getWidth(), lienzo.getHeight()), "png", archivo);
            detalle.setText("Imagen guardada en " + archivo.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(), "Exportar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignorada) {
                // Se usa el look and feel de Java.
            }
            new VentanaFractales().setVisible(true);
        });
    }
}
