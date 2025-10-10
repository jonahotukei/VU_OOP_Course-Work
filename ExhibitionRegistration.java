import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/**
 * ExhibitionRegistrationApp.java
 * 
 * A single-file Swing application for registering participants for the SALSA Dance Festival.
 * - Uses UCanAccess JDBC driver to talk to an Access database (VUE_Exhibition.accdb)
 * - Supports full CRUD via PreparedStatements
 * - Uploads and displays an image path for each participant ID card
 * - Includes input validation and exception handling
 * 
 * NOTE: Update DB_PATH to point to your local VUE_Exhibition.accdb file and make sure UCanAccess
 * and dependent jars are on the classpath when compiling/running.
 *
 * Author: Generated for case study
 */
public class ExhibitionRegistration extends JFrame implements ActionListener {

    // --- EDIT THIS PATH to the actual location of your Access file ---
    private static final String DB_PATH = "C:/users/HP/Desktop/VUE_Exhibition.accdb";
    private static final String DB_URL = "jdbc:ucanaccess://" + DB_PATH;

    // GUI components
    private JTextField txtRegID, txtName, txtDept, txtPartner, txtContact, txtEmail;
    private JLabel lblImagePreview;
    private String imagePath = null;

    private JButton btnRegister, btnSearch, btnUpdate, btnDelete, btnClear, btnExit, btnUpload;

    public ExhibitionRegistration() {
        setTitle("SALSA Festival - Participant Registration");
        setSize(860, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 118, 232));
        header.setPreferredSize(new Dimension(0, 80));
        JLabel lblTitle = new JLabel("SALSA FESTIVAL - Participant Registration", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Main center panel with form and image
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(250, 250, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Registration ID:"), gbc);
        gbc.gridx = 1;
        txtRegID = new JTextField(18);
        form.add(txtRegID, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Participant's Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(30);
        form.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        txtDept = new JTextField(20);
        form.add(txtDept, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Dancing Partner:"), gbc);
        gbc.gridx = 1;
        txtPartner = new JTextField(20);
        form.add(txtPartner, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Contact Number:"), gbc);
        gbc.gridx = 1;
        txtContact = new JTextField(15);
        form.add(txtContact, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Email Address:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(25);
        form.add(txtEmail, gbc);

        // Buttons panel (below form)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        btnRegister = new JButton("Register");
        btnRegister.setBackground(new Color(72, 179, 77));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.addActionListener(this);

        btnSearch = new JButton("Search");
        btnSearch.setBackground(new Color(66, 133, 244));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.addActionListener(this);

        btnUpdate = new JButton("Update");
        btnUpdate.setBackground(new Color(255, 193, 7));
        btnUpdate.setForeground(Color.BLACK);
        btnUpdate.addActionListener(this);

        btnDelete = new JButton("Delete");
        btnDelete.setBackground(new Color(219, 68, 55));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(this);

        btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(120, 144, 156));
        btnClear.setForeground(Color.WHITE);
        btnClear.addActionListener(this);

        btnExit = new JButton("Exit");
        btnExit.setBackground(new Color(33, 33, 33));
        btnExit.setForeground(Color.WHITE);
        btnExit.addActionListener(this);

        btnPanel.add(btnRegister);
        btnPanel.add(btnSearch);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnExit);

        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        form.add(btnPanel, gbc);

        center.add(form, BorderLayout.CENTER);

        // Right side: image preview and upload
        JPanel right = new JPanel();
        right.setPreferredSize(new Dimension(300, 0));
        right.setLayout(new BorderLayout(8, 8));
        right.setBackground(new Color(245, 245, 245));
        right.setBorder(BorderFactory.createTitledBorder("University ID Image"));

        lblImagePreview = new JLabel("No Image", SwingConstants.CENTER);
        lblImagePreview.setPreferredSize(new Dimension(260, 340));
        lblImagePreview.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));
        right.add(lblImagePreview, BorderLayout.CENTER);

        btnUpload = new JButton("Upload Image");
        btnUpload.addActionListener(e -> chooseImage());
        btnUpload.setBackground(new Color(106, 90, 205));
        btnUpload.setForeground(Color.WHITE);
        right.add(btnUpload, BorderLayout.SOUTH);

        center.add(right, BorderLayout.EAST);

        add(center, BorderLayout.CENTER);

        // Small footer
        JLabel footer = new JLabel("Guild Office - Victoria University  |  SALSA Festival Registration", SwingConstants.CENTER);
        footer.setPreferredSize(new Dimension(0, 28));
        footer.setForeground(new Color(80,80,80));
        add(footer, BorderLayout.SOUTH);

        // Make UI visible
        setVisible(true);

        // Attempt to connect to DB once (so user sees warning early)
        try (Connection conn = connectDB()) {
            if (conn != null) {
                System.out.println("Connected to database: " + DB_PATH);
            }
        } catch (Exception ex) {
            // ignore - user will see error when performing DB action
        }
    }

    private Connection connectDB() throws SQLException {
        // Caller must ensure DB_PATH is correct and UCanAccess is on the classpath
        return DriverManager.getConnection(DB_URL);
    }

    // Button actions
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnRegister) {
            insertParticipant();
        } else if (src == btnSearch) {
            searchParticipant();
        } else if (src == btnUpdate) {
            updateParticipant();
        } else if (src == btnDelete) {
            deleteParticipant();
        } else if (src == btnClear) {
            clearFields();
        } else if (src == btnExit) {
            int confirm = JOptionPane.showConfirmDialog(this, "Exit application?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) System.exit(0);
        }
    }

    // --- CRUD operations ---
    private void insertParticipant() {
        if (!validateInput(true)) return;

        String sql = "INSERT INTO Participants (RegistrationID, Name, Department, Partner, Contact, Email, IDImagePath) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connectDB(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, txtRegID.getText().trim());
            pst.setString(2, txtName.getText().trim());
            pst.setString(3, txtDept.getText().trim());
            pst.setString(4, txtPartner.getText().trim());
            pst.setString(5, txtContact.getText().trim());
            pst.setString(6, txtEmail.getText().trim());
            pst.setString(7, imagePath);

            int r = pst.executeUpdate();
            if (r > 0) {
                JOptionPane.showMessageDialog(this, "Participant registered successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed.");
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            JOptionPane.showMessageDialog(this, "Registration ID already exists. Use a unique ID.", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showError("Error inserting participant", ex);
        }
    }

    private void searchParticipant() {
        String regID = txtRegID.getText().trim();
        if (regID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Registration ID to search.");
            return;
        }

        String sql = "SELECT * FROM Participants WHERE RegistrationID = ?";
        try (Connection conn = connectDB(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, regID);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    txtName.setText(rs.getString("Name"));
                    txtDept.setText(rs.getString("Department"));
                    txtPartner.setText(rs.getString("Partner"));
                    txtContact.setText(rs.getString("Contact"));
                    txtEmail.setText(rs.getString("Email"));
                    imagePath = rs.getString("IDImagePath");
                    renderImageFromPath(imagePath);
                    JOptionPane.showMessageDialog(this, "Participant found and loaded.");
                } else {
                    JOptionPane.showMessageDialog(this, "No participant found with Registration ID: " + regID);
                }
            }
        } catch (SQLException ex) {
            showError("Error searching participant", ex);
        }
    }

    private void updateParticipant() {
        if (!validateInput(true)) return;
        String sql = "UPDATE Participants SET Name=?, Department=?, Partner=?, Contact=?, Email=?, IDImagePath=? WHERE RegistrationID=?";

        try (Connection conn = connectDB(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtDept.getText().trim());
            pst.setString(3, txtPartner.getText().trim());
            pst.setString(4, txtContact.getText().trim());
            pst.setString(5, txtEmail.getText().trim());
            pst.setString(6, imagePath);
            pst.setString(7, txtRegID.getText().trim());

            int r = pst.executeUpdate();
            if (r > 0) JOptionPane.showMessageDialog(this, "Participant updated successfully.");
            else JOptionPane.showMessageDialog(this, "No matching Registration ID found to update.");
        } catch (SQLException ex) {
            showError("Error updating participant", ex);
        }
    }

    private void deleteParticipant() {
        String regID = txtRegID.getText().trim();
        if (regID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Registration ID to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete participant with ID: " + regID + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM Participants WHERE RegistrationID = ?";
        try (Connection conn = connectDB(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, regID);
            int r = pst.executeUpdate();
            if (r > 0) {
                JOptionPane.showMessageDialog(this, "Participant deleted.");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "No matching Registration ID found to delete.");
            }
        } catch (SQLException ex) {
            showError("Error deleting participant", ex);
        }
    }
    

    // --- Image upload / render ---
    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select University ID Image");
        chooser.setAcceptAllFileFilterUsed(false);
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif", "bmp");
        chooser.addChoosableFileFilter(filter);

        int choice = chooser.showOpenDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            imagePath = f.getAbsolutePath();
            renderImageFromPath(imagePath);
        }
    }

    private void renderImageFromPath(String path) {
        if (path == null || path.trim().isEmpty()) {
            lblImagePreview.setIcon(null);
            lblImagePreview.setText("No Image");
            return;
        }
        try {
            BufferedImage img = ImageIO.read(new File(path));
            if (img == null) throw new IOException("Not a valid image file");
            Image scaled = img.getScaledInstance(lblImagePreview.getWidth(), lblImagePreview.getHeight(), Image.SCALE_SMOOTH);
            lblImagePreview.setIcon(new ImageIcon(scaled));
            lblImagePreview.setText("");
        } catch (IOException ex) {
            lblImagePreview.setIcon(null);
            lblImagePreview.setText("Image load failed");
            System.err.println("Failed to load image: " + ex.getMessage());
        }
    }

    // --- Utilities ---
    private boolean validateInput(boolean checkRegID) {
        if (checkRegID && txtRegID.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Registration ID is required.");
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Participant name is required.");
            return false;
        }
        if (txtDept.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department is required.");
            return false;
        }
        String phone = txtContact.getText().trim();
        if (phone.isEmpty() || !phone.matches("\\+?[0-9]{7,15}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid contact number (7-15 digits, optional leading +).");
            return false;
        }
        String email = txtEmail.getText().trim();
        if (email.isEmpty() || !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.");
            return false;
        }
        return true;
    }

    private boolean isValidEmail(String email) {
        // Basic email regex for validation
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.compile(emailRegex).matcher(email).matches();
    }

    private void clearFields() {
        txtRegID.setText("");
        txtName.setText("");
        txtDept.setText("");
        txtPartner.setText("");
        txtContact.setText("");
        txtEmail.setText("");
        imagePath = null;
        lblImagePreview.setIcon(null);
        lblImagePreview.setText("No Image");
    }

    private void showError(String message, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, message + "\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        // Swing must be started on the EDT
        SwingUtilities.invokeLater(() -> new ExhibitionRegistration());
    }
}

