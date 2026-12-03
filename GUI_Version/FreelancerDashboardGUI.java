import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Freelancer screen: gigs (create/edit/delete), orders, offers, messages, earnings */
public class FreelancerDashboardGUI extends JFrame {
    private final Freelancer freelancer;
    private final DefaultTableModel gigM = UI.model("ID", "Title", "Category", "Price (TK)", "Days");
    private final DefaultTableModel orderM = UI.model("ID", "Title", "Client", "Amount (TK)", "Status");
    private final DefaultTableModel offerM = UI.model("ID", "From", "Title", "Description", "Price (TK)", "Status");
    private final JTable gigT = UI.table(gigM), orderT = UI.table(orderM), offerT = UI.table(offerM);
    private final JLabel earnedL = new JLabel(), pendingL = new JLabel(), ratingL = new JLabel(), badgeL = new JLabel(), skillsL = new JLabel();
    private final MessagePanel messagePanel;

    public FreelancerDashboardGUI(Freelancer freelancer) {
        this.freelancer = freelancer;
        this.messagePanel = new MessagePanel(freelancer.getEmail());
        setTitle("Freelancer Dashboard - " + freelancer.getName());
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Gigs", gigsTab());
        tabs.addTab("My Orders", ordersTab());
        tabs.addTab("Custom Offers", offersTab());
        tabs.addTab("Messages", messagePanel);
        tabs.addTab("Earnings", earningsTab());
        add(tabs, BorderLayout.CENTER);

        // Logout button at the top-left so it is always visible
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton logout = UI.button("< Logout (Back to Login)", () -> { dispose(); new MainGUI(); });
        logout.setFont(logout.getFont().deriveFont(Font.BOLD, 14f));
        top.add(logout);
        add(top, BorderLayout.NORTH);

        refresh();
        setVisible(true);
    }

    /** Tab 1: create, edit price, delete gigs */
    private JPanel gigsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(gigT), BorderLayout.CENTER);
        p.add(UI.buttons(
            UI.button("Create Gig", this::createGig),
            UI.button("Edit Price", () -> {
                Gig g = Store.findGig(UI.selectedId(gigT));
                g.setPrice(UI.num(UI.ask(this, "New price (TK):")));
                Store.save(); refresh(); UI.info(this, "Gig updated.");
            }),
            UI.button("Delete Gig", () -> {
                Gig g = Store.findGig(UI.selectedId(gigT));
                if (JOptionPane.showConfirmDialog(this, "Delete this gig?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                Store.gigs.remove(g); Store.save(); refresh();
            })), BorderLayout.SOUTH);
        return p;
    }

    /** Tab 2: see orders and submit finished work */
    private JPanel ordersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(orderT), BorderLayout.CENTER);
        p.add(UI.buttons(UI.button("Submit Work", () -> {
            Store.submitWork(Store.findOrder(UI.selectedId(orderT)));
            refresh(); UI.info(this, "Work submitted. Waiting for client approval.");
        })), BorderLayout.SOUTH);
        return p;
    }

    /** Tab 3: accept custom offers (creates an order + escrow) */
    private JPanel offersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(offerT), BorderLayout.CENTER);
        p.add(UI.buttons(UI.button("Accept Offer", () -> {
            Order o = Store.acceptOffer(Store.findOffer(UI.selectedId(offerT)));
            refresh(); UI.info(this, "Offer accepted. Order " + o.getOrderId() + " created.");
        })), BorderLayout.SOUTH);
        return p;
    }

    /** Tab 5: total earned, pending funds, rating, badge */
    private JPanel earningsTab() {
        JPanel p = new JPanel(new GridLayout(5, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        for (JLabel l : new JLabel[]{skillsL, earnedL, pendingL, ratingL, badgeL}) { l.setFont(l.getFont().deriveFont(Font.BOLD, 16f)); p.add(l); }
        return p;
    }

    /** Dialog form to publish a new gig */
    private void createGig() {
        JTextField t = new JTextField(), c = new JTextField(), pr = new JTextField(), d = new JTextField();
        Object[] form = {"Title:", t, "Category:", c, "Price (TK):", pr, "Delivery days:", d};
        if (JOptionPane.showConfirmDialog(this, form, "Create Gig", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Store.createGig(freelancer, t.getText(), c.getText(), UI.num(pr.getText()), Integer.parseInt(d.getText().trim()));
            refresh(); UI.info(this, "Gig created successfully!");
        } catch (NumberFormatException ex) {
            UI.error(this, "Please enter valid numbers for price and days.");
        } catch (IllegalArgumentException ex) {
            UI.error(this, ex.getMessage());
        }
    }

    /** Reloads every table and label from the Store */
    private void refresh() {
        gigM.setRowCount(0);
        for (Gig g : Store.gigs) {
            if (g.getFreelancerEmail().equalsIgnoreCase(freelancer.getEmail()))
                gigM.addRow(new Object[]{g.getGigId(), g.getTitle(), g.getCategory(), g.getPrice(), g.getDeliveryDays()});
        }
        orderM.setRowCount(0);
        for (Order o : Store.orders) {
            if (!o.getFreelancerEmail().equalsIgnoreCase(freelancer.getEmail())) continue;
            orderM.addRow(new Object[]{o.getOrderId(), o.getTitle(), o.getClientEmail(), o.getAmount(), o.getStatus()});
        }
        offerM.setRowCount(0);
        for (CustomOffer o : Store.offers) {
            if (o.getFreelancerEmail().equalsIgnoreCase(freelancer.getEmail()))
                offerM.addRow(new Object[]{o.getOfferId(), o.getClientEmail(), o.getTitle(), o.getDescription(), o.getPrice(), o.getStatus()});
        }
        skillsL.setText("Skills: " + freelancer.getSkillList());
        earnedL.setText("Total Earned: " + UI.money(freelancer.getTotalEarnings()));
        pendingL.setText("Pending Funds (in escrow): " + UI.money(freelancer.getPendingEscrow()));
        ratingL.setText(String.format("Rating: %.1f stars (%d reviews)", freelancer.getRatingScore(), freelancer.getRatingCount()));
        badgeL.setText("Badge Level: " + freelancer.getBadgeLevel());
        messagePanel.refresh();
    }
}