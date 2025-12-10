import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Main extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private JTextField tytulField;
    private JTextField autorField;
    private JTextField rokField;

    private Connection connection;

    public Main() {
        setTitle("crud");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connect();
        initUI();
        loadData();
    }

    private void connect() {
        try {
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ksiegarnia",
                    "root",
                    "root"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "blad: " + e.getMessage());
        }
    }

    private void initUI() {
        model = new DefaultTableModel(new String[]{"ID", "Tytuł", "Autor", "Rok"}, 0);
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2));

        inputPanel.add(new JLabel("Tytuł:"));
        tytulField = new JTextField();
        inputPanel.add(tytulField);

        inputPanel.add(new JLabel("Autor:"));
        autorField = new JTextField();
        inputPanel.add(autorField);

        inputPanel.add(new JLabel("Rok wydania:"));
        rokField = new JTextField();
        inputPanel.add(rokField);

        JButton addBtn = new JButton("Dodaj");
        JButton deleteBtn = new JButton("Usuń");
        JButton updateBtn = new JButton("Aktualizuj");

        inputPanel.add(addBtn);
        inputPanel.add(deleteBtn);
        inputPanel.add(updateBtn);

        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addBook());
        deleteBtn.addActionListener(e -> deleteBook());
        updateBtn.addActionListener(e -> updateBook());
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM ksiazki");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Błąd ładowania danych: " + e.getMessage());
        }
    }

    private void addBook() {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)"
            );
            ps.setString(1, tytulField.getText());
            ps.setString(2, autorField.getText());
            ps.setInt(3, Integer.parseInt(rokField.getText()));

            ps.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Błąd dodawania: " + e.getMessage());
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz książkę!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        try {
            PreparedStatement ps = connection.prepareStatement("DELETE FROM ksiazki WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Błąd usuwania: " + e.getMessage());
        }
    }

    private void updateBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz książkę!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        try {
            PreparedStatement ps = connection.prepareStatement(
                    "UPDATE ksiazki SET tytul = ?, autor = ?, rok_wydania = ? WHERE id = ?"
            );
            ps.setString(1, tytulField.getText());
            ps.setString(2, autorField.getText());
            ps.setInt(3, Integer.parseInt(rokField.getText()));
            ps.setInt(4, id);

            ps.executeUpdate();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Błąd aktualizacji: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

//mateusz staszek
