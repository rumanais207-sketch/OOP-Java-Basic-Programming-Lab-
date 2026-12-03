import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Inbox + send-message tab used by both dashboards */
public class MessagePanel extends JPanel {
    private final String me;
    private final DefaultTableModel model = UI.model("From", "To", "Time", "Message");

    public MessagePanel(String myEmail) {
        this.me = myEmail;
        setLayout(new BorderLayout());
        add(new JScrollPane(UI.table(model)), BorderLayout.CENTER);
        add(UI.buttons(
            UI.button("Send Message", () -> {
                String to = UI.ask(this, "Receiver email:");
                String text = UI.ask(this, "Message:");
                Store.sendMessage(me, to, text);
                refresh();
                UI.info(this, "Message sent.");
            }),
            UI.button("Refresh", this::refresh)), BorderLayout.SOUTH);
        refresh();
    }

    /** Reloads the messages sent to or by this user */
    public void refresh() {
        model.setRowCount(0);
        for (Message m : Store.messages) {
            if (m.getFrom().equalsIgnoreCase(me) || m.getTo().equalsIgnoreCase(me))
                model.addRow(new Object[]{m.getFrom(), m.getTo(), m.getTime(), m.getText()});
        }
    }
}
