import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Small helper methods shared by all Swing screens */
public class UI {
    /** An action that may throw; errors are shown in a dialog automatically */
    public interface Task { void run() throws Exception; }

    /** Thrown when the user presses Cancel in a dialog (silently ignored) */
    public static class Cancel extends RuntimeException {}

    /** Read-only table model */
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    /** ID (first column) of the selected row */
    public static String selectedId(JTable t) {
        int r = t.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Please select a row first.");
        return t.getValueAt(r, 0).toString();
    }

    /** Button that runs a task and shows any error message */
    public static JButton button(String text, Task task) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            try { task.run(); }
            catch (Cancel c) { /* user cancelled */ }
            catch (Exception ex) { error(b, ex.getMessage() == null ? ex.toString() : ex.getMessage()); }
        });
        return b;
    }

    public static JPanel buttons(JButton... bs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : bs) p.add(b);
        return p;
    }

    public static void info(Component p, String m) { JOptionPane.showMessageDialog(p, m, "FSBMS", JOptionPane.INFORMATION_MESSAGE); }
    public static void error(Component p, String m) { JOptionPane.showMessageDialog(p, m, "Error", JOptionPane.ERROR_MESSAGE); }

    /** Asks for text; throws Cancel if the dialog is closed */
    public static String ask(Component p, String label) {
        String s = JOptionPane.showInputDialog(p, label);
        if (s == null) throw new Cancel();
        return s.trim();
    }

    /** Parses a number or throws a friendly error */
    public static double num(String s) {
        try { return Double.parseDouble(s.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Please enter a valid number."); }
    }

    public static String money(double v) { return String.format("%.2f TK", v); }
}