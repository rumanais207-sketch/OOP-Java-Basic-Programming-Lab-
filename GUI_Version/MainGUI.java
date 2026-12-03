import javax.swing.*;
import java.awt.*;

/** Login and registration window (app entry point) */
public class MainGUI extends JFrame {
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Client", "Freelancer"});
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField skillsField = new JTextField();

    public MainGUI() {
        setTitle("FSBMS - Login & Register");
        setSize(480, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(new JLabel("Select Role:"));            panel.add(roleBox);
        panel.add(new JLabel("Name (register only):"));   panel.add(nameField);
        panel.add(new JLabel("Email:"));                  panel.add(emailField);
        panel.add(new JLabel("Password:"));               panel.add(passwordField);
        panel.add(new JLabel("Skills (freelancer):"));    panel.add(skillsField);
        skillsField.setEnabled(false);
        roleBox.addActionListener(e -> skillsField.setEnabled("Freelancer".equals(roleBox.getSelectedItem())));

        panel.add(UI.button("Login", this::login));
        panel.add(UI.button("Register", this::register));
        add(panel);
        setVisible(true);
    }

    /** Checks credentials + role, then opens the matching dashboard */
    private void login() {
        String email = emailField.getText();
        String pass = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();
        if (email.trim().isEmpty() || pass.isEmpty()) { UI.error(this, "Fill all fields!"); return; }
        User u = Store.login(email, pass, role);
        if (u == null) { UI.error(this, "Invalid credentials!"); return; }
        dispose();
        if (u instanceof Client) new ClientDashboardGUI((Client) u);
        else new FreelancerDashboardGUI((Freelancer) u);
    }

    /** Validates input and saves a new Client or Freelancer */
    private void register() {
        String err = Store.register((String) roleBox.getSelectedItem(), nameField.getText(), emailField.getText(),
                new String(passwordField.getPassword()), skillsField.getText());
        if (err != null) UI.error(this, err);
        else UI.info(this, "Registration successful! Please log in.");
    }

    /** App entry point: load saved data, then show login window */
    public static void main(String[] args) {
        Store.load();
        SwingUtilities.invokeLater(MainGUI::new);
    }
}