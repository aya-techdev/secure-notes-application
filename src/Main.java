import java.util.HashMap;

public class Main {
    public static void main(String[] args) {
        // Run GUI in Event Dispatch Thread
        javax.swing.SwingUtilities.invokeLater(() -> new LoginPage());
    }
}



