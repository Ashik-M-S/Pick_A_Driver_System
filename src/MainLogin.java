import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MainLogin extends JFrame {

    private JPanel cardPanel;
    private CardLayout cardLayout;

    private JTextField loginNameField, loginPhoneField;
    private JRadioButton userLoginRadio, driverLoginRadio;

    public MainLogin() {
        super("Pick A Driver - Login/Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Layout for switching screens
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        add(cardPanel, BorderLayout.CENTER);

        // Add panels
        cardPanel.add(createLoginPanel(), "LOGIN_SCREEN");
        cardPanel.add(createRegisterPanel(), "REGISTER_SCREEN");

        cardLayout.show(cardPanel, "LOGIN_SCREEN");

        getContentPane().setBackground(new Color(245, 248, 250));
        setSize(480, 460);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================================================
    // LOGIN PANEL
    // ================================================
    private JPanel createLoginPanel() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(245, 248, 250));
        main.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel mainTitle = new JLabel(" Pick A Driver", SwingConstants.CENTER);
        mainTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        mainTitle.setForeground(new Color(40, 70, 120));

        JLabel subTitle = new JLabel("Connecting car owners to drivers", SwingConstants.CENTER);
        subTitle.setFont(new Font("SansSerif", Font.ITALIC, 15));
        subTitle.setForeground(new Color(90, 110, 140));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(mainTitle);
        titlePanel.add(subTitle);

        main.add(titlePanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        loginNameField = styledTextField();
        loginPhoneField = styledTextField();

        addRow(formPanel, gbc, "Name:", loginNameField, 0);
        addRow(formPanel, gbc, "Phone Number:", loginPhoneField, 1);

        userLoginRadio = new JRadioButton("User", true);
        driverLoginRadio = new JRadioButton("Driver");
        styleRadio(userLoginRadio);
        styleRadio(driverLoginRadio);

        ButtonGroup group = new ButtonGroup();
        group.add(userLoginRadio);
        group.add(driverLoginRadio);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        radioPanel.setOpaque(false);
        radioPanel.add(new JLabel("Account Type:"));
        radioPanel.add(userLoginRadio);
        radioPanel.add(driverLoginRadio);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(radioPanel, gbc);

        JButton loginBtn = styledButton("Login", new Color(60, 120, 200));
        JButton registerBtn = styledButton("Register", new Color(100, 160, 80));

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setOpaque(false);
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        gbc.gridy = 3;
        formPanel.add(btnPanel, gbc);

        main.add(formPanel, BorderLayout.CENTER);

        // === Actions ===
        loginBtn.addActionListener(e -> attemptLogin());
        registerBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "REGISTER_SCREEN");
            pack();
            setLocationRelativeTo(null);
        });

        return main;
    }

    // ================================================
    // REGISTRATION PANEL
    // ================================================
    private JPanel createRegisterPanel() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(245, 248, 250));
        main.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Register New Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(50, 80, 130));
        main.add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> regAccountType = new JComboBox<>(new String[]{"User", "Driver"});
        JTextField nameR = styledTextField();
        JTextField phoneR = styledTextField();
        JTextField locationR = styledTextField();

        JPanel driverPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        driverPanel.setOpaque(false);
        JTextField ageR = styledTextField();
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField fareR = styledTextField();

        driverPanel.add(new JLabel("Age:")); driverPanel.add(ageR);
        driverPanel.add(new JLabel("Gender:")); driverPanel.add(genderBox);
        driverPanel.add(new JLabel("Fare ($/hr):")); driverPanel.add(fareR);
        driverPanel.setVisible(false);

        addRow(panel, gbc, "Account Type:", regAccountType, 0);
        addRow(panel, gbc, "Name:", nameR, 1);
        addRow(panel, gbc, "Phone Number:", phoneR, 2);
        addRow(panel, gbc, "Location:", locationR, 3);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(driverPanel, gbc);

        regAccountType.addActionListener(e -> {
            driverPanel.setVisible(regAccountType.getSelectedItem().equals("Driver"));
            pack();
        });

        JButton backBtn = styledButton("Back to Login", new Color(180, 70, 70));
        JButton completeBtn = styledButton("Complete Registration", new Color(60, 140, 100));

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setOpaque(false);
        btnPanel.add(backBtn);
        btnPanel.add(completeBtn);

        main.add(panel, BorderLayout.CENTER);
        main.add(btnPanel, BorderLayout.SOUTH);

        // === Actions ===
        backBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "LOGIN_SCREEN");
            pack();
            setLocationRelativeTo(null);
        });

        completeBtn.addActionListener(e -> attemptRegistration(
                regAccountType, nameR, phoneR, locationR, ageR, genderBox, fareR));

        return main;
    }

    // ================================================
    // LOGIN LOGIC (same as your original code)
    // ================================================
    private void attemptLogin() {
        String type = userLoginRadio.isSelected() ? "User" : "Driver";
        String name = loginNameField.getText().trim();
        String phone = loginPhoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and phone number.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String table = type.equals("User") ? "USER" : "DRIVER";
            String nameCol = type.equals("User") ? "UNAME" : "DNAME";
            String phoneCol = type.equals("User") ? "U_PHO" : "D_PHO";
            String idCol = type.equals("User") ? "U_ID" : "D_ID";

            String sql = "SELECT " + idCol + " FROM " + table + " WHERE " + nameCol + " = ? AND " + phoneCol + " = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, phone);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int id = rs.getInt(idCol);
                    JOptionPane.showMessageDialog(this, "Welcome " + name + "!");
                    if ("User".equals(type)) {
                        new UserInterface(id, name); // same as before
                    } else {
                        new DriverInterface(id, name); // same as before
                    }
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "No " + type.toLowerCase() + " found with these credentials.");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage());
        }
    }

    // ================================================
    // REGISTRATION LOGIC (same as your original)
    // ================================================
    private void attemptRegistration(JComboBox<String> regAccountType, JTextField nameFieldR, JTextField phoneFieldR,
                                     JTextField locationField, JTextField ageField, JComboBox<String> genderBox,
                                     JTextField fareField) {
        String type = (String) regAccountType.getSelectedItem();
        String name = nameFieldR.getText().trim();
        String phone = phoneFieldR.getText().trim();
        String location = locationField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if ("User".equals(type)) {
                String sql = "INSERT INTO USER (UNAME, U_PHO, U_LOC) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name);
                    ps.setString(2, phone);
                    ps.setString(3, location);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "User registered! You can now log in.");
                    cardLayout.show(cardPanel, "LOGIN_SCREEN");
                }
            } else {
                String ageStr = ageField.getText().trim();
                String fareStr = fareField.getText().trim();
                if (ageStr.isEmpty() || fareStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill in age and fare for drivers.");
                    return;
                }

                int age = Integer.parseInt(ageStr);
                int fare = Integer.parseInt(fareStr);
                String gender = (String) genderBox.getSelectedItem();

                String sql = "INSERT INTO DRIVER (DNAME, D_AGE, GENDER, D_DIST, D_LOC, D_PHO, FARE) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name);
                    ps.setInt(2, age);
                    ps.setString(3, gender);
                    ps.setString(4, location);
                    ps.setString(5, location);
                    ps.setString(6, phone);
                    ps.setInt(7, fare);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Driver registered! You can now log in.");
                    cardLayout.show(cardPanel, "LOGIN_SCREEN");
                }
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Age and Fare must be valid whole numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage());
        }
    }

    // ================================================
    // HELPER STYLING METHODS
    // ================================================
    private JTextField styledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 210, 230), 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JButton styledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.darker());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
        return btn;
    }

    private void styleRadio(JRadioButton r) {
        r.setOpaque(false);
        r.setFont(new Font("SansSerif", Font.PLAIN, 14));
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainLogin::new);
    }
}
