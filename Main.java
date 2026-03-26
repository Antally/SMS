public class Main {
    public static void main(String[] args) {
        // Launch the GUI
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MainPage().setVisible(true);
        });
    }
}
