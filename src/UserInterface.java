import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.SimpleDateFormat;


public class UserInterface extends JFrame {
    private int userId;
    private String userName;
    private JTable driversTable, requestsTable;
    private DefaultTableModel driversModel, requestsModel;
    private JTextField searchLocationField;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    // 🎨 Color scheme inspired by your image
    private final Color BG_COLOR = new Color(235, 242, 250);
    private final Color BUTTON_COLOR = new Color(70, 130, 180);
    private final Color BUTTON_HOVER = new Color(50, 110, 160);
    private final Color LOGOUT_COLOR = new Color(200, 50, 50); // Red for Logout
    private final Color LOGOUT_HOVER = new Color(170, 30, 30);
    private final Color HEADER_COLOR = new Color(41, 87, 154);
    private final Color ROW_COLOR_1 = new Color(245, 249, 255);
    private final Color ROW_COLOR_2 = new Color(230, 240, 250);
    private final Color TABLE_SELECTION = new Color(200, 220, 240);

    public UserInterface(int userId, String userName) {
        super("User Dashboard: " + userName + " (ID: " + userId + ")");
        this.userId = userId;
        this.userName = userName;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(220, 230, 240));
        tabbedPane.addTab("Send Request", createSendRequestPanel());
        tabbedPane.addTab("View Requests", createViewRequestsPanel());

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createSendRequestPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Drivers"));

        GridBagConstraints gbc = new GridBagConstraints();
        searchLocationField = new JTextField(20);
        styleTextField(searchLocationField);

        JButton searchButton = createStyledButton("Search", BUTTON_COLOR, BUTTON_HOVER);
        JButton sendRequestButton = createStyledButton("Send Request", BUTTON_COLOR, BUTTON_HOVER);

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        searchPanel.add(searchLocationField, gbc);
        gbc.gridx = 2;
        searchPanel.add(searchButton, gbc);
        gbc.gridx = 3;
        searchPanel.add(sendRequestButton, gbc);

        String[] driverColumns = {"Name", "Age", "Gender", "Location", "Fare ($/hr)", "ID"};
        driversModel = new DefaultTableModel(driverColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        driversTable = createStyledTable(driversModel);
        // Hide the ID column
        driversTable.getColumnModel().getColumn(5).setMinWidth(0);
        driversTable.getColumnModel().getColumn(5).setMaxWidth(0);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(driversTable), BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchDrivers());
        sendRequestButton.addActionListener(e -> sendRequest());

        return panel;
    }

    private JPanel createViewRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] requestColumns = {"ID", "Status", "Date", "Driver Name", "Driver Phone"};
        requestsModel = new DefaultTableModel(requestColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        requestsTable = createStyledTable(requestsModel);

        JButton refreshButton = createStyledButton("Refresh", BUTTON_COLOR, BUTTON_HOVER);
        refreshButton.setPreferredSize(new Dimension(150, 35));
        refreshButton.addActionListener(e -> loadUserRequests());

        // --- NEW: Logout Button ---
        JButton logoutButton = createStyledButton("Logout", LOGOUT_COLOR, LOGOUT_HOVER);
        logoutButton.setPreferredSize(new Dimension(150, 35));
        logoutButton.addActionListener(e -> logout());
        // -------------------------

        // Container for Refresh and Logout buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(BG_COLOR);
        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton); // Add the logout button here

        panel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH); // Attach the button panel

        loadUserRequests();
        return panel;
    }

    // =======================================================
    // 🔑 NEW LOGOUT METHOD 🔑
    // =======================================================
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this, "Are you sure you want to log out?",
            "Confirm Logout", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            // Close the current window
            dispose();
            
            // Open the MainLogin window (assuming MainLogin is accessible/in the same package)
            new MainLogin(); 
        }
    }

    // =======================================================
    // Style Helpers (Updated to accept color parameters)
    // =======================================================

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            // Alternate row colors
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? ROW_COLOR_1 : ROW_COLOR_2);
                } else {
                    c.setBackground(TABLE_SELECTION);
                }
                return c;
            }
        };

        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.BLACK);
        table.setGridColor(new Color(210, 210, 210));
        table.setShowGrid(true);
        table.setSelectionBackground(TABLE_SELECTION);

        // Center align content
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        return table;
    }

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 220)));
    }

    // =======================================================
    // Data & Logic Methods (Unchanged)
    // =======================================================

    private void searchDrivers() {
        String location = searchLocationField.getText().trim();
        driversModel.setRowCount(0);
        if (location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Location.");
            return;
        }

        String sql = "SELECT D_ID, DNAME, D_AGE, GENDER, D_LOC, FARE FROM DRIVER WHERE D_LOC LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + location + "%");
            ResultSet rs = ps.executeQuery();
            boolean found = false;
            while (rs.next()) {
                found = true;
                driversModel.addRow(new Object[]{
                        rs.getString("DNAME"),
                        rs.getInt("D_AGE"),
                        rs.getString("GENDER"),
                        rs.getString("D_LOC"),
                        rs.getInt("FARE"),
                        rs.getInt("D_ID")
                });
            }
            if (!found) {
                JOptionPane.showMessageDialog(this, "No drivers found.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void sendRequest() {
        int row = driversTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a driver first.");
            return;
        }
        int driverId = (int) driversModel.getValueAt(row, 5);
        String sql = "INSERT INTO REQUEST (STATUS, U_ID, D_ID, DATE) VALUES ('PENDING', ?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, driverId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Request sent successfully!");
            loadUserRequests();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void loadUserRequests() {
        requestsModel.setRowCount(0);
        String sql = "SELECT R.REQ_ID, R.STATUS, R.DATE, D.DNAME, D.D_PHO " +
                     "FROM REQUEST R LEFT JOIN DRIVER D ON R.D_ID = D.D_ID " +
                     "WHERE R.U_ID = ? ORDER BY R.DATE DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                requestsModel.addRow(new Object[]{
                        rs.getInt("REQ_ID"),
                        rs.getString("STATUS"),
                        dateFormat.format(rs.getTimestamp("DATE")),
                        rs.getString("DNAME") != null ? rs.getString("DNAME") : "-",
                        rs.getString("D_PHO") != null ? rs.getString("D_PHO") : "-"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }
}