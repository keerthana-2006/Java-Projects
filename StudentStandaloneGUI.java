import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class StudentStandaloneGUI extends JFrame {
    private JTextField txtRegNo, txtName, txtDept, txtPhone, txtDob;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private StudentRecordManagement dbManager;

    // Colors
    private final Color PRIMARY = new Color(41, 128, 185); 
    private final Color DANGER = new Color(231, 76, 60);   
    private final Color SUCCESS = new Color(39, 174, 96);  
    private final Color BG_COLOR = new Color(245, 247, 250);     

    public StudentStandaloneGUI() {
        dbManager = new StudentRecordManagement();
        setupModernTheme();

        setTitle("Standalone Student Management System");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG_COLOR);

        // --- TOP HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel titleLabel = new JLabel("🎓 Student Record Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel mainWrapper = new JPanel(new BorderLayout(20, 20));
        mainWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainWrapper.setOpaque(false);
        add(mainWrapper, BorderLayout.CENTER);

        // --- LEFT PANEL (FORM) ---
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel formTitle = new JLabel("Student Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(formTitle);

        txtRegNo = createStyledTextField();
        txtName = createStyledTextField();
        txtDept = createStyledTextField();
        txtPhone = createStyledTextField();
        txtDob = createStyledTextField();

        formPanel.add(createInputGroup("Registration No:", txtRegNo));
        formPanel.add(createInputGroup("Full Name:", txtName));
        formPanel.add(createInputGroup("Department:", txtDept));
        formPanel.add(createInputGroup("Phone Number:", txtPhone));
        formPanel.add(createInputGroup("DOB (DD/MM/YYYY):", txtDob));

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setOpaque(false);
        formWrapper.add(formPanel, BorderLayout.NORTH);
        formWrapper.setPreferredSize(new Dimension(320, 0));
        mainWrapper.add(formWrapper, BorderLayout.WEST);

        // --- CENTER PANEL (TABLE) ---
        String[] columns = {"Reg No", "Name", "Dept", "Phone", "DOB", "Age"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable dataTable = new JTable(tableModel);
        
        dataTable.setRowHeight(35);
        dataTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dataTable.setSelectionBackground(new Color(230, 242, 255));
        dataTable.setSelectionForeground(Color.BLACK);
        dataTable.setShowVerticalLines(false);
        dataTable.setGridColor(new Color(230, 230, 230));

        JTableHeader tableHeader = dataTable.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableHeader.setBackground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(100, 40));
        ((DefaultTableCellRenderer)tableHeader.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainWrapper.add(scrollPane, BorderLayout.CENTER);

        // --- BOTTOM PANEL (BUTTONS) ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel.setOpaque(false);

        JButton btnInsert = createStyledButton("➕ Insert Record", SUCCESS);
        JButton btnSearch = createStyledButton("🔍 Search", PRIMARY);
        JButton btnDelete = createStyledButton("🗑️ Delete", DANGER);
        JButton btnViewAll = createStyledButton("🔄 Refresh Data", Color.DARK_GRAY);
        JButton btnClear = createStyledButton("✨ Clear Form", Color.GRAY);
        
        btnPanel.add(btnInsert); btnPanel.add(btnSearch); 
        btnPanel.add(btnDelete); btnPanel.add(btnViewAll); btnPanel.add(btnClear);

        statusLabel = new JLabel("  Status: Ready.");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLabel.setForeground(Color.DARK_GRAY);
        
        bottomPanel.add(btnPanel, BorderLayout.WEST);
        bottomPanel.add(statusLabel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- ACTIONS (Local Processing) ---
        btnInsert.addActionListener(e -> processAction("INSERT"));
        btnSearch.addActionListener(e -> processAction("SEARCH"));
        btnDelete.addActionListener(e -> processAction("DELETE"));
        btnViewAll.addActionListener(e -> processAction("VIEW_ALL"));
        btnClear.addActionListener(e -> {
            txtRegNo.setText(""); txtName.setText(""); txtDept.setText("");
            txtPhone.setText(""); txtDob.setText("");
        });

        processAction("VIEW_ALL"); // Load initial data
    }

    // UI Helpers
    private JPanel createInputGroup(String labelText, JTextField textField) {
        JPanel group = new JPanel(new BorderLayout(0, 5));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setBorder(new EmptyBorder(0, 0, 15, 0));
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(Color.DARK_GRAY);
        group.add(label, BorderLayout.NORTH);
        group.add(textField, BorderLayout.CENTER);
        return group;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTextField createStyledTextField() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setPreferredSize(new Dimension(250, 35)); 
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return txt;
    }

    // --- LOCAL FILE PROCESSING (NO SERVER) ---
    private void processAction(String action) {
        final String regNo = txtRegNo.getText().trim();
        Student studentToInsert = null;

        if (action.equals("INSERT")) {
            try {
                Student.validateDateOfBirth(txtDob.getText());
                studentToInsert = new Student(regNo, txtName.getText(), txtDept.getText(), txtPhone.getText(), txtDob.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else if (action.equals("SEARCH") || action.equals("DELETE")) {
            if (regNo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a Registration Number!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        statusLabel.setText("  Processing...");
        final Student finalStudent = studentToInsert;

        // Use a background thread so the GUI doesn't freeze while reading the hard drive
        new Thread(() -> {
            String resultMsg = "";
            List<Student> tableData = null;

            if (action.equals("INSERT")) {
                resultMsg = dbManager.insertRecord(finalStudent);
                if (resultMsg.startsWith("SUCCESS")) tableData = dbManager.getAllRecords();
            } 
            else if (action.equals("DELETE")) {
                resultMsg = dbManager.deleteRecord(regNo);
                if (resultMsg.startsWith("SUCCESS")) tableData = dbManager.getAllRecords();
            } 
            else if (action.equals("SEARCH")) {
                tableData = dbManager.searchRecord(regNo);
                resultMsg = tableData.isEmpty() ? "ERROR: Record not found." : "SUCCESS: Record found.";
            } 
            else if (action.equals("VIEW_ALL")) {
                tableData = dbManager.getAllRecords();
                resultMsg = "SUCCESS: Data refreshed.";
            }

            final String finalMsg = resultMsg;
            final List<Student> finalData = tableData;

            // Update GUI back on the main thread
            SwingUtilities.invokeLater(() -> {
                if (finalData != null) {
                    tableModel.setRowCount(0);
                    for (Student s : finalData) {
                        tableModel.addRow(new Object[]{s.getRegNo(), s.getName(), s.getDept(), s.getPhone(), s.getDob(), s.getAge()});
                    }
                }
                
                if (finalMsg.startsWith("ERROR")) {
                    JOptionPane.showMessageDialog(this, finalMsg, "Error", JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("  Status: Failed.");
                } else {
                    statusLabel.setText("  Status: " + finalMsg);
                    if (action.equals("INSERT") || action.equals("DELETE")) {
                        JOptionPane.showMessageDialog(this, finalMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            });
        }).start();
    }

    private void setupModernTheme() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentStandaloneGUI().setVisible(true));
    }
}