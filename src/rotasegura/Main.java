package rotasegura;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import rotasegura.view.TelaPrincipal;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new TelaPrincipal().setVisible(true);
        });
    }
}
