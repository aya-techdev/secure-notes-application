import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.HashMap;

public class LoginPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn, resetBtn, signUpBtn;
    private HashMap<String, User> users;
    private int attempts = 0;
    private final int MAX_ATTEMPTS = 5;

    public LoginPage() {
        users = new HashMap<>();
        loadUsersFromFile(); // Load users at startup

        setTitle("Login");
        setSize(400, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        loginBtn = new JButton("Login");
        resetBtn = new JButton("Reset");
        add(loginBtn);
        add(resetBtn);

        add(new JLabel("Don't have an account?"));
        signUpBtn = new JButton("Sign Up");
        add(signUpBtn);

        // ------------------- ACTIONS -------------------
        loginBtn.addActionListener(e -> loginAction());
        resetBtn.addActionListener(e -> resetAction());
        signUpBtn.addActionListener(e -> new SignUpPage(users));

        setVisible(true);
    }

    // ------------------- LOGIN ACTION -------------------
    private void loginAction() {
        if (attempts >= MAX_ATTEMPTS) {
            JOptionPane.showMessageDialog(this, "Too many attempts. Try again later.");
            return;
        }

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        if (!users.containsKey(username)) {
            attempts++;
            JOptionPane.showMessageDialog(this, "User not found! Attempts left: " + (MAX_ATTEMPTS - attempts));
            return;
        }

        User user = users.get(username);
        if (SecurityUtils.verifyPassword(password, user.getHashedPassword(), user.getSalt())) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            new WelcomePage(user); // Open WelcomePage
            this.dispose();
        } else {
            attempts++;
            JOptionPane.showMessageDialog(this, "Incorrect password! Attempts left: " + (MAX_ATTEMPTS - attempts));
        }
    }

    // ------------------- RESET ACTION -------------------
    private void resetAction() {
        usernameField.setText("");
        passwordField.setText("");
    }

    // ------------------- LOAD USERS -------------------
    private void loadUsersFromFile() {
        try {
            File file = new File("users.txt");
            if (!file.exists()) return;

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    String username = parts[0];
                    String hashedPassword = parts[1];
                    String salt = parts[2];
                    String aesKey = parts[3];
                    users.put(username, new User(username, hashedPassword, salt, aesKey));
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------- MAIN -------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
