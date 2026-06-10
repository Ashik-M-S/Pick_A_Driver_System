import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class DriverInterface extends JFrame {
    private int driverId;
    private String driverName;
    private JTable incomingTable, pastTable;
    private DefaultTableModel incomingModel, pastModel;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private JTextField fareField;

    public DriverInterface(int driverId, String driverName) {
        super("Driver Dashboard: " + driverName + " (ID: " + driverId + ")");
        this.driverId = driverId;
        this.driverName = driverName;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 250, 255));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(220, 230, 240));

        tabbedPane.addTab("Incoming Requests", createIncomingPanel());
        tabbedPane.addTab("Past Requests", createPastPanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createIncomingPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 250, 255));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==== Top panel - Update fare ====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(new Color(245, 250, 255));
        fareField = new JTextField(10);
        styleTextField(fareField);

        JButton updateFareButton = createStyledButton("Update Fare");
        topPanel.add(new JLabel("New Fare ($/hr):"));
        topPanel.add(fareField);
        topPanel.add(updateFareButton);
        updateFareButton.addActionListener(e -> updateFare());

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ==== Table ====
        String[] columns = {"Request ID", "User Name", "User Phone", "User Location", "Date"};
        incomingModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        incomingTable = createStyledTable(incomingModel);

        JScrollPane scrollPane = new JScrollPane(incomingTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ==== Buttons under table ====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(245, 250, 255));
        

        JButton acceptButton = createStyledButton("Accept");
        JButton rejectButton = createStyledButton("Reject");
        JButton refreshButton = createStyledButton("Refresh");
        JButton deleteAccountButton = createStyledButton("Delete Account");

        
        // NEW: Logout button
        JButton logoutButton = createStyledButton("Logout");
        logoutButton.setBackground(new Color(200, 50, 50)); // Red color for logout
        logoutButton.addActionListener(e -> logout());

        acceptButton.addActionListener(e -> updateRequestStatus("ACCEPTED"));
        rejectButton.addActionListener(e -> updateRequestStatus("REJECTED"));
        refreshButton.addActionListener(e -> loadIncomingRequests());
        deleteAccountButton.addActionListener(e -> deleteAccount());

        buttonPanel.add(acceptButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteAccountButton);
        buttonPanel.add(logoutButton); // Add the logout button

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        loadIncomingRequests();

        return mainPanel;
    }

    private JPanel createPastPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 250, 255));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Added User Phone and Location columns
        String[] columns = {"Request ID", "Status", "User Name", "Phone Number", "User Location", "Date"};
        pastModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        pastTable = createStyledTable(pastModel);

        JScrollPane scrollPane = new JScrollPane(pastTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JButton refreshButton = createStyledButton("Refresh");
        refreshButton.setPreferredSize(new Dimension(150, 35));
        refreshButton.addActionListener(e -> loadPastRequests());

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);
        loadPastRequests();
        return panel;
    }

    // ===== Style Helpers (Unchanged from your preferred style) =====
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setSelectionBackground(new Color(173, 216, 230));
        table.setGridColor(new Color(200, 200, 200));
        table.setShowGrid(true);

        // Header style - Blue background, white text
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Alternate row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color evenColor = new Color(240, 248, 255);
            private final Color oddColor = Color.WHITE;
            {
                setHorizontalAlignment(SwingConstants.CENTER);
            }
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                         boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) c.setBackground(row % 2 == 0 ? evenColor : oddColor);
                return c;
            }
        });

        return table;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return button;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 220)));
    }

    // ===== Data & Logic Methods =====
    private void loadIncomingRequests() {
        incomingModel.setRowCount(0);
        String sql = """
                 SELECT r.REQ_ID, u.UNAME, u.U_PHO, u.U_LOC, r.DATE
                 FROM REQUEST r JOIN USER u ON r.U_ID = u.U_ID
                 WHERE r.D_ID = ? AND r.STATUS = 'PENDING'
                 ORDER BY r.DATE DESC
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                incomingModel.addRow(new Object[]{
                    rs.getInt("REQ_ID"),
                    rs.getString("UNAME"),
                    rs.getString("U_PHO"),
                    rs.getString("U_LOC"),
                    dateFormat.format(rs.getTimestamp("DATE"))
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateRequestStatus(String status) {
        int selectedRow = incomingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request.");
            return;
        }
        int reqId = (int) incomingModel.getValueAt(selectedRow, 0);
        String sql = "UPDATE REQUEST SET STATUS = ? WHERE REQ_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reqId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Request " + reqId + " updated to " + status);
            loadIncomingRequests();
            loadPastRequests();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadPastRequests() {
        pastModel.setRowCount(0);
        String sql = """
                 SELECT r.REQ_ID, r.STATUS, u.UNAME, u.U_PHO, u.U_LOC, r.DATE
                 FROM REQUEST r JOIN USER u ON r.U_ID = u.U_ID
                 WHERE r.D_ID = ? AND r.STATUS <> 'PENDING'
                 ORDER BY r.DATE DESC
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                pastModel.addRow(new Object[]{
                    rs.getInt("REQ_ID"),
                    rs.getString("STATUS"),
                    rs.getString("UNAME"),
                    rs.getString("U_PHO"),
                    rs.getString("U_LOC"),
                    dateFormat.format(rs.getTimestamp("DATE"))
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateFare() {
        String fareText = fareField.getText().trim();
        if (fareText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a fare value.");
            return;
        }
        try {
            int fare = Integer.parseInt(fareText);
            String sql = "UPDATE DRIVER SET FARE = ? WHERE D_ID = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, fare);
                ps.setInt(2, driverId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Fare updated to $" + fare + "/hr");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to delete your account?",
                "Delete Account", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                // Delete requests linked to this driver first
                try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM REQUEST WHERE D_ID = ?")) {
                    ps1.setInt(1, driverId);
                    ps1.executeUpdate();
                }
                // Then delete the driver account
                try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM DRIVER WHERE D_ID = ?")) {
                    ps2.setInt(1, driverId);
                    ps2.executeUpdate();
                }
                JOptionPane.showMessageDialog(this, "Account deleted.");
                dispose();
                new MainLogin(); // Return to login screen
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this, "Are you sure you want to log out?",
            "Confirm Logout", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            // Open the MainLogin window to return to the start
            new MainLogin(); 
        }
    }
}