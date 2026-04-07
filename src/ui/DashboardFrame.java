package ui;

import dao.AttendanceDao;
import dao.MarkDao;
import dao.StudentDao;
import model.Student;
import service.AnalyticsService;
import service.StudentService;
import util.CsvExportUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final StudentService studentService;
    private final AnalyticsService analyticsService;
    
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    
    private JTextField txtName, txtCourse, txtSearch;
    private JButton btnAdd, btnDelete, btnUpdate;

    public DashboardFrame() {
        StudentDao sDao = new StudentDao();
        this.studentService = new StudentService(sDao);
        this.analyticsService = new AnalyticsService(sDao, new MarkDao(), new AttendanceDao());

        initUI();
        loadTableData();
    }

    private void initUI() {
        setTitle("SmartStudentAnalytics - Unified Production Dashboard");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        buildMenuBar();
        buildNorthPanel();
        buildWestPanel();
        buildCenterPanel();
    }

    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem exportItem = new JMenuItem("Export Grid to local CSV");
        exportItem.addActionListener(e -> exportCsv());
        JMenuItem logoutItem = new JMenuItem("Log Session Out");
        logoutItem.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("Dashboards");
        JMenuItem analyticsItem = new JMenuItem("Open Analytics Core");
        analyticsItem.addActionListener(e -> new AnalyticsDialog(this, analyticsService).setVisible(true));
        viewMenu.add(analyticsItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        setJMenuBar(menuBar);
    }

    private void buildNorthPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        panel.add(new JLabel("Search Filter: "));
        txtSearch = new JTextField(35);
        
        // Native table sorter updates bounds when text changes
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        panel.add(txtSearch);
        add(panel, BorderLayout.NORTH);
    }

    private void filterTable() {
        String text = txtSearch.getText();
        if (text.trim().length() == 0) {
            rowSorter.setRowFilter(null);
        } else {
            // Case insensitive real-time regex filtering across all index columns smoothly
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    private void buildWestPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 1, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Manage Student Entities"));
        panel.setPreferredSize(new Dimension(280, 0));

        panel.add(new JLabel("Mapped Name:"));
        txtName = new JTextField();
        panel.add(txtName);

        panel.add(new JLabel("Enrolled Course:"));
        txtCourse = new JTextField();
        panel.add(txtCourse);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 5, 5));
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Modify");
        btnDelete = new JButton("Drop");

        btnAdd.addActionListener(e -> executeStudentAction("add"));
        btnUpdate.addActionListener(e -> executeStudentAction("update"));
        btnDelete.addActionListener(e -> executeStudentAction("delete"));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);

        panel.add(new JLabel()); // Separator
        panel.add(btnPanel);
        add(panel, BorderLayout.WEST);
    }

    private void buildCenterPanel() {
        String[] columns = {"Unique ID", "Full Target Name", "Assigned Course Route"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        
        // Standard production click-to-sort logic binding natively over core tables
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                // Secures model bounds correctly converting filtered views -> index models cleanly 
                int viewRow = table.getSelectedRow();
                int modelRow = table.convertRowIndexToModel(viewRow);
                txtName.setText(tableModel.getValueAt(modelRow, 1).toString());
                txtCourse.setText(tableModel.getValueAt(modelRow, 2).toString());
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void executeStudentAction(String action) {
        String name = txtName.getText().trim();
        String course = txtCourse.getText().trim();

        if (action.equals("add")) {
            if (name.isEmpty() || course.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be dropped empty.", "Constraint Drop", JOptionPane.WARNING_MESSAGE);
                return;
            }
            encapsulateQueryThread(() -> studentService.addStudent(name, course));
        } else {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Target an active row selection from explicitly listed items first.", "Scope Condition", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(selectedRow);
            int id = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());

            if (action.equals("update")) {
                if (name.isEmpty() || course.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Target fields explicitly empty constraints dropped.", "Scope Mismatch", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                encapsulateQueryThread(() -> studentService.updateStudent(id, name, course));
            } else if (action.equals("delete")) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you confident deleting this persistent mapped target?", "Execute Trap Warning", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    encapsulateQueryThread(() -> studentService.deleteStudent(id));
                }
            }
        }
    }

    // Reduces duplicate background worker threading mappings significantly natively
    private void encapsulateQueryThread(Runnable databaseTask) {
        setInteractiveStates(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                databaseTask.run();
                return null;
            }
            @Override
            protected void done() {
                loadTableData(); // Automatically resets table view safely returning visual control 
            }
        };
        worker.execute();
    }

    private void loadTableData() {
        setInteractiveStates(false);
        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() {
                return studentService.getAllStudents();
            }
            @Override
            protected void done() {
                try {
                    List<Student> activeList = get();
                    tableModel.setRowCount(0); // Flush table cache mapping safely
                    for (Student s : activeList) {
                        tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getCourse()});
                    }
                    txtSearch.setText("");
                    filterTable();
                    setInteractiveStates(true);
                } catch (Exception e) {
                    setInteractiveStates(true);
                    JOptionPane.showMessageDialog(DashboardFrame.this, "Isolated load parsing failed across bounds.", "System Exception", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void setInteractiveStates(boolean isResponsive) {
        btnAdd.setEnabled(isResponsive);
        btnUpdate.setEnabled(isResponsive);
        btnDelete.setEnabled(isResponsive);
        txtSearch.setEnabled(isResponsive);
        if(isResponsive) {
            txtName.setText("");
            txtCourse.setText("");
        }
    }

    private void exportCsv() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Table mapping isolated array drops zero content output states.", "Export Constraint", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export CSV Framework Logic Payload");
        int targetSelection = fileChooser.showSaveDialog(this);
        
        if (targetSelection == JFileChooser.APPROVE_OPTION) {
            File targetFile = fileChooser.getSelectedFile();
            if (!targetFile.getName().toLowerCase().endsWith(".csv")) {
                targetFile = new File(targetFile.getAbsolutePath() + ".csv");
            }
            
            final File outputMapping = targetFile;
            SwingWorker<Boolean, Void> exporter = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() {
                    List<Student> students = studentService.getAllStudents();
                    return CsvExportUtil.exportToCsv(students, outputMapping);
                }
                @Override
                protected void done() {
                    try {
                        if (get()) JOptionPane.showMessageDialog(DashboardFrame.this, "Logic successfully bound payload directly to file layout targets natively.", "Output Operation Success", JOptionPane.INFORMATION_MESSAGE);
                        else JOptionPane.showMessageDialog(DashboardFrame.this, "IO write trace trapped output.", "Failure Scope", JOptionPane.ERROR_MESSAGE);
                    } catch (Exception e) {
                         JOptionPane.showMessageDialog(DashboardFrame.this, "Target scope failure mapping logic exceptions.", "System Trapped Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            exporter.execute();
        }
    }
}
