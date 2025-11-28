import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class WelcomePage extends JFrame {

    private User currentUser;

    public WelcomePage(User user) {
        this.currentUser = user;

        setTitle("Welcome");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername() + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(welcomeLabel);

        JButton profileBtn = new JButton("Profile");
        JButton notesBtn = new JButton("Notes");
        JButton logoutBtn = new JButton("Logout");

        add(profileBtn);
        add(notesBtn);
        add(logoutBtn);

        // ------------------- ACTIONS -------------------
        profileBtn.addActionListener(e -> new ProfilePage(currentUser));
        notesBtn.addActionListener(e -> new NotesPage(currentUser));
        logoutBtn.addActionListener(e -> logoutAction());

        setVisible(true);
    }

    private void logoutAction() {
        JOptionPane.showMessageDialog(this, "You have been logged out.");
        new LoginPage(); // Open login page again
        this.dispose();
    }
}
