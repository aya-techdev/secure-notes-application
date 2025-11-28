import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class NotesPage extends JFrame {

    private User currentUser;
    private DefaultListModel<String> listModel;
    private JList<String> notesList;

    public NotesPage(User user) {
        this.currentUser = user;

        loadNotesFromFile(); // Load notes from file

        setTitle(currentUser.getUsername() + "'s Notes");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Your Notes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        refreshListModel();
        notesList = new JList<>(listModel);
        notesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(notesList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add Note");
        JButton editBtn = new JButton("Edit Note");
        JButton deleteBtn = new JButton("Delete Note");
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // ------------------- ACTIONS -------------------
        addBtn.addActionListener(e -> addNoteAction());
        editBtn.addActionListener(e -> editNoteAction());
        deleteBtn.addActionListener(e -> deleteNoteAction());

        setVisible(true);
    }

    // ------------------- NOTES ACTIONS -------------------
    private void addNoteAction() {
        String note = JOptionPane.showInputDialog(this, "Enter your new note:");
        if (note != null && !note.trim().isEmpty()) {
            currentUser.addNote(note);
            refreshListModel();
            saveNotesToFile();
        }
    }

    private void editNoteAction() {
        int index = notesList.getSelectedIndex();
        if (index >= 0) {
            String decrypted = currentUser.decryptNote(currentUser.getNotes().get(index));
            String updated = JOptionPane.showInputDialog(this, "Edit note:", decrypted);
            if (updated != null && !updated.trim().isEmpty()) {
                currentUser.editNote(index, updated);
                refreshListModel();
                saveNotesToFile();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a note to edit!");
        }
    }

    private void deleteNoteAction() {
        int index = notesList.getSelectedIndex();
        if (index >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this note?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                currentUser.deleteNote(index);
                refreshListModel();
                saveNotesToFile();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a note to delete!");
        }
    }

    // ------------------- HELPER METHODS -------------------
    private void refreshListModel() {
        listModel.clear();
        for (String encrypted : currentUser.getNotes()) {
            listModel.addElement(currentUser.decryptNote(encrypted));
        }
    }

    private void saveNotesToFile() {
        try {
            File folder = new File("notes");
            if (!folder.exists()) folder.mkdirs();
            File file = new File(folder, currentUser.getUsername() + ".txt");
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            for (String note : currentUser.getNotes()) {
                writer.write(note); // write encrypted note
                writer.newLine();
            }
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadNotesFromFile() {
        try {
            File file = new File("notes/" + currentUser.getUsername() + ".txt");
            if (!file.exists()) return;
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                currentUser.getNotes().add(line); // encrypted notes
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
