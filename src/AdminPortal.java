import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.text.SimpleDateFormat;

// IMPORTANT: Assume User, Driver, and DBConnection classes are accessible 
// (either in separate files or defined here, but not requiring DAO methods).

public class AdminPortal extends JFrame {
    
    // Define table models
    private DefaultTableModel userModel, driverModel, requestModel;

    public AdminPortal() {
        super("Administrator Portal - All Data View");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("All Users", createUsersPanel());
        tabbedPane.addTab("All Drivers", createDriversPanel());
        tabbedPane.addTab("All Requests", createRequestsPanel());

        add(tabbedPane, BorderLayout.CENTER);
        
        // Initial load of data (now calling internal methods that run queries)
        loadAllUsers();
        loadAllDrivers();
        loadAllRequests();

        setSize(1000, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }
// -----------------------------------------------------------------------------------
// Panel and GUI Setup Methods (No change from previous version - omitted for brevity)
// -----------------------------------------------------------------------------------

    private JPanel createUsersPanel() {
        // ... (GUI code as before)
        JPanel panel = new JPanel(new BorderLayout());
        String[] userColumns = {"ID", "Name", "Phone", "Location"};
        userModel = new DefaultTableModel(userColumns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable userTable = new JTable(userModel);
        JButton refreshButton = new JButton("Refresh Users");
        refreshButton.addActionListener(e -> loadAllUsers());
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDriversPanel() {
        // ... (GUI code as before)
        JPanel panel = new JPanel(new BorderLayout());
        String[] driverColumns = {"ID", "Name", "Age", "Gender", "Location", "Phone", "Fare ($/hr)"};
        driverModel = new DefaultTableModel(driverColumns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 || columnIndex == 2 || columnIndex == 6 ? Integer.class : String.class;
            }
        };
        JTable driverTable = new JTable(driverModel);
        JButton refreshButton = new JButton("Refresh Drivers");
        refreshButton.addActionListener(e -> loadAllDrivers());
        panel.add(new JScrollPane(driverTable), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRequestsPanel() {
        // ... (GUI code as before)
        JPanel panel = new JPanel(new BorderLayout());
        String[] requestColumns = {"Req ID", "Status", "Date", "User Name", "Driver Name"};
        requestModel = new DefaultTableModel(requestColumns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable requestTable = new JTable(requestModel);
        JButton refreshButton = new JButton("Refresh Requests");
        refreshButton.addActionListener(e -> loadAllRequests());
        panel.add(new JScrollPane(requestTable), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);
        return panel;
    }
    
// -----------------------------------------------------------------------------------
// New Data Fetching Logic (Queries run directly within the GUI class)
// -----------------------------------------------------------------------------------

    private void loadAllUsers() {
        userModel.setRowCount(0);
        String sql = "SELECT U_ID, UNAME, U_PHO, U_LOC FROM USER";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                // We only need the data for the table, no need to instantiate the User object fully
                userModel.addRow(new Object[]{
                    rs.getInt("U_ID"), 
                    rs.getString("UNAME"), 
                    rs.getString("U_PHO"), 
                    rs.getString("U_LOC")
                });
            }
        } catch (SQLException e) { 
            JOptionPane.showMessageDialog(this, "Error fetching users: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE); 
        }
    }

    private void loadAllDrivers() {
        driverModel.setRowCount(0);
        String sql = "SELECT D_ID, DNAME, D_AGE, GENDER, D_LOC, D_PHO, FARE FROM DRIVER";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                driverModel.addRow(new Object[]{
                    rs.getInt("D_ID"), 
                    rs.getString("DNAME"), 
                    rs.getInt("D_AGE"), 
                    rs.getString("GENDER"), 
                    rs.getString("D_LOC"), 
                    String.valueOf(rs.getLong("D_PHO")), 
                    rs.getInt("FARE")
                });
            }
        } catch (SQLException e) { 
            JOptionPane.showMessageDialog(this, "Error fetching drivers: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE); 
        }
    }
    
    private void loadAllRequests() {
        requestModel.setRowCount(0);
        String sql = "SELECT R.REQ_ID, R.STATUS, R.DATE, U.UNAME, D.DNAME " +
                     "FROM REQUEST R " +
                     "JOIN USER U ON R.U_ID = U.U_ID " +
                     "JOIN DRIVER D ON R.D_ID = D.D_ID " +
                     "ORDER BY R.DATE DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            while (rs.next()) {
                // Store as a String array for easy table model insertion
                requestModel.addRow(new String[]{
                    String.valueOf(rs.getInt("REQ_ID")),
                    rs.getString("STATUS"),
                    dateFormat.format(rs.getTimestamp("DATE")),
                    rs.getString("UNAME"),
                    rs.getString("DNAME")
                });
            }
        } catch (SQLException e) { 
            JOptionPane.showMessageDialog(this, "Error fetching requests: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE); 
        }
    }

// -----------------------------------------------------------------------------------
// Main Entry Point
// -----------------------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Launch the GUI directly
                new AdminPortal();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to initialize Admin Portal: " + e.getMessage(), 
                                              "Fatal Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}