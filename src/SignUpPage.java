import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.HashMap;

public class SignUpPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton signUpBtn, cancelBtn;
    private HashMap<String, User> users;

    public SignUpPage(HashMap<String, User> usersMap) {
        this.users = usersMap;

        setTitle("Sign Up");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        signUpBtn = new JButton("Sign Up");
        cancelBtn = new JButton("Cancel");
        add(signUpBtn);
        add(cancelBtn);

        // ------------------- ACTIONS -------------------
        signUpBtn.addActionListener(e -> signUpAction());
        cancelBtn.addActionListener(e -> this.dispose());

        setVisible(true);
    }

    private void signUpAction() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Input validation
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty!");
            return;
        }

        if (users.containsKey(username)) {
            JOptionPane.showMessageDialog(this, "Username already exists!");
            return;
        }

        try {
            // Create new user
            User newUser = new User(username, password);
            users.put(username, newUser);

            // Save user to file
            saveUserToFile(newUser);

            JOptionPane.showMessageDialog(this, "Sign Up Successful! You can now log in.");
            this.dispose(); // close sign up page

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred during sign up.");
            ex.printStackTrace();
        }
    }

    // ------------------- SAVE USER -------------------
    private void saveUserToFile(User user) {
        try {
            File file = new File("users.txt");
            if (!file.exists()) file.createNewFile();
            BufferedWriter writer = new BufferedWriter(new FileWriter(file, true)); // append mode
            // Format: username|hashedPassword|salt|aesKey
            writer.write(user.getUsername() + "|" + user.getHashedPassword() + "|" +
                    user.getSalt() + "|" + user.getAESKey());
            writer.newLine();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
