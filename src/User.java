import java.util.ArrayList;

public class User {

    private String username;
    private String hashedPassword;
    private String salt;
    private String aesKey; // per-user AES key
    private String name;
    private int age;
    private String email;
    private ArrayList<String> notes; // encrypted notes

    // Constructor for new user
    public User(String username, String password) {
        try {
            this.username = username;
            this.salt = SecurityUtils.generateSalt();
            this.hashedPassword = SecurityUtils.hashPassword(password, salt);
            // Derive AES key from hashed password
            this.aesKey = SecurityUtils.deriveAESKeyFromPassword(hashedPassword);
            this.notes = new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Constructor for loading existing user from file
    public User(String username, String hashedPassword, String salt, String aesKey) {
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.salt = salt;
        this.aesKey = aesKey;
        this.notes = new ArrayList<>();
    }

    // ------------------- GETTERS -------------------
    public String getUsername() { return username; }
    public String getHashedPassword() { return hashedPassword; }
    public String getSalt() { return salt; }
    public String getAESKey() { return aesKey; }
    public ArrayList<String> getNotes() { return notes; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getEmail() { return email; }

    // ------------------- SETTERS -------------------
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setEmail(String email) { this.email = email; }

    // ------------------- NOTES METHODS -------------------
    public void addNote(String note) {
        String encrypted = SecurityUtils.encryptAES(note, aesKey);
        if (encrypted != null) notes.add(encrypted);
    }

    public void editNote(int index, String newNote) {
        if (index >= 0 && index < notes.size()) {
            String encrypted = SecurityUtils.encryptAES(newNote, aesKey);
            if (encrypted != null) notes.set(index, encrypted);
        }
    }

    public void deleteNote(int index) {
        if (index >= 0 && index < notes.size()) notes.remove(index);
    }

    public String decryptNote(String encryptedNote) {
        return SecurityUtils.decryptAES(encryptedNote, aesKey);
    }
}
