import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class ProfilePage extends JFrame {

    private User currentUser;
    private JTextField nameField, ageField, emailField;
    private JButton saveBtn;

    public ProfilePage(User user) {
        this.currentUser = user;

        setTitle("Profile");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        add(new JLabel("Name:"));
        nameField = new JTextField(user.getName() != null ? user.getName() : "");
        add(nameField);

        add(new JLabel("Age:"));
        ageField = new JTextField(user.getAge() != 0 ? String.valueOf(user.getAge()) : "");
        add(ageField);

        add(new JLabel("Email:"));
        emailField = new JTextField(user.getEmail() != null ? user.getEmail() : "");
        add(emailField);

        saveBtn = new JButton("Save");
        add(new JLabel("")); // empty placeholder
        add(saveBtn);

        saveBtn.addActionListener(e -> saveProfile());

        setVisible(true);
    }

    private void saveProfile() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled!");
            return;
        }

        try {
            int age = Integer.parseInt(ageText);
            currentUser.setName(name);
            currentUser.setAge(age);
            currentUser.setEmail(email);

            saveProfileToFile();
            JOptionPane.showMessageDialog(this, "Profile saved successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be a number!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving profile!");
            e.printStackTrace();
        }
    }

    private void saveProfileToFile() {
        try {
            File folder = new File("profiles");
            if (!folder.exists()) folder.mkdirs();
            File file = new File(folder, currentUser.getUsername() + ".txt");
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));

            // Encrypt profile fields using user's AES key
            writer.write("name|" + SecurityUtils.encryptAES(currentUser.getName(), currentUser.getAESKey()));
            writer.newLine();
            writer.write("age|" + SecurityUtils.encryptAES(String.valueOf(currentUser.getAge()), currentUser.getAESKey()));
            writer.newLine();
            writer.write("email|" + SecurityUtils.encryptAES(currentUser.getEmail(), currentUser.getAESKey()));
            writer.newLine();

            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Optional: load profile from file (for future)
    public void loadProfileFromFile() {
        try {
            File file = new File("profiles/" + currentUser.getUsername() + ".txt");
            if (!file.exists()) return;

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    String field = parts[0];
                    String decrypted = SecurityUtils.decryptAES(parts[1], currentUser.getAESKey());
                    switch (field) {
                        case "name" -> currentUser.setName(decrypted);
                        case "age" -> currentUser.setAge(Integer.parseInt(decrypted));
                        case "email" -> currentUser.setEmail(decrypted);
                    }
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
