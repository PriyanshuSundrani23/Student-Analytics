package ui;

import dao.UserDao;
import service.UserService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    
    private final UserService userService;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrame() {
        this.userService = new UserService(new UserDao());
        initUI();
    }

    private void initUI() {
        setTitle("SmartStudentAnalytics - Secured Gate");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        panel.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        panel.add(txtUsername);

        panel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        panel.add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> attemptLogin());
        
        panel.add(new JLabel()); // Aesthetic grid alignment placeholder shift
        panel.add(btnLogin);

        add(panel, BorderLayout.CENTER);
    }

    private void attemptLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Empty logic input fields actively blocked.", "Validation Guard", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Encapsulate execution bounding preventing explicit dispatch locks against standard event handling threading traces
        btnLogin.setEnabled(false);
        btnLogin.setText("Authenticating...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return userService.authenticate(username, password);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        dispose(); // Purge authentication frames
                        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this, "Network rejected mapping credentials against targeted host database tables.", "Access Violation", JOptionPane.ERROR_MESSAGE);
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Asynchronous constraint faults blocking return network mappings.", "Fatal Fault", JOptionPane.ERROR_MESSAGE);
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");
                }
            }
        };
        worker.execute();
    }
}
