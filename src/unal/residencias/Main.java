package unal.residencias;

import unal.residencias.ui.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada del prototipo SAPRU (interfaz grafica).
 * Ejecutar: java -cp bin unal.residencias.Main
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                unal.residencias.ui.Estilo.aplicarGlobal();
            } catch (Exception ignorada) {
                // si falla se usa el aspecto por defecto de Java
            }
            new VentanaPrincipal(new GestorResidencias()).setVisible(true);
        });
    }
}
