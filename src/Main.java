import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChefKoltsegekApp app = new ChefKoltsegekApp();
            app.setVisible(true);
        });
    }
}

