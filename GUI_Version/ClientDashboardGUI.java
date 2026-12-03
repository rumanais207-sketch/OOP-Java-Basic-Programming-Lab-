import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Client screen: search/hire, orders, reviews, offers, messages, wallet */
public class ClientDashboardGUI extends JFrame {
    private final Client client;
    private final DefaultTableModel gigM = UI.model("ID", "Title", "Category", "Price (TK)", "Days", "Seller", "Rating");
    private final DefaultTableModel orderM = UI.model("ID", "Title", "Seller", "Amount (TK)", "Status", "Reviewed");
    private final DefaultTableModel offerM = UI.model("ID", "To", "Title", "Price (TK)", "Status");
    private final JTable gigT = UI.table(gigM), orderT = UI.table(orderM), offerT = UI.table(offerM);
    private final JTextField kwField = new JTextField(12), minField = new JTextField("0", 4);
    private final JLabel walletL = new JLabel(), spentL = new JLabel(), escrowL = new JLabel();
    private final MessagePanel messagePanel;

    public ClientDashboardGUI(Client client) {
        this.client = client;
        this.messagePanel = new MessagePanel(client.getEmail());
        setTitle("Client Dashboard - " + client.getName());
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Search & Hire", searchTab());
        tabs.addTab("My Orders", ordersTab());
        tabs.addTab("Custom Offers", offersTab());
        tabs.addTab("Messages", messagePanel);
        tabs.addTab("Wallet & Spending", walletTab());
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

    /** Tab 1: filter gigs by skill keyword + rating, then place an order */
    private JPanel searchTab() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Skill / keyword:")); top.add(kwField);
        top.add(new JLabel("Min rating:")); top.add(minField);
        top.add(UI.button("Search", this::refresh));
        JPanel p = new JPanel(new BorderLayout());
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(gigT), BorderLayout.CENTER);
        p.add(UI.buttons(UI.button("Hire / Place Order", this::placeOrder)), BorderLayout.SOUTH);
        return p;
    }

    /** Tab 2: track status, approve (release escrow), cancel (refund), review */
    private JPanel ordersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(orderT), BorderLayout.CENTER);
        p.add(UI.buttons(
            UI.button("Approve Work & Release Payment", () -> {
                Store.approveOrder(Store.findOrder(UI.selectedId(orderT)));
                refresh(); UI.info(this, "Work approved. Payment released to the freelancer.");
            }),
            UI.button("Cancel Order (Refund)", () -> {
                Store.cancelOrder(Store.findOrder(UI.selectedId(orderT)));
                refresh(); UI.info(this, "Order cancelled. Money refunded to your wallet.");
            }),
            UI.button("Leave Review", this::leaveReview)), BorderLayout.SOUTH);
        return p;
    }

    /** Tab 3: send a custom offer to a freelancer */
    private JPanel offersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(offerT), BorderLayout.CENTER);
        p.add(UI.buttons(UI.button("Send Custom Offer", () -> {
            String to = UI.ask(this, "Freelancer email:");
            String title = UI.ask(this, "Offer title:");
            String desc = UI.ask(this, "Description:");
            double price = UI.num(UI.ask(this, "Price (TK):"));
            Store.sendOffer(client, to, title, desc, price);
            refresh(); UI.info(this, "Custom offer sent.");
        })), BorderLayout.SOUTH);
        return p;
    }

    /** Tab 5: wallet, total spent, active escrow, deposit */
    private JPanel walletTab() {
        JPanel p = new JPanel(new GridLayout(5, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        for (JLabel l : new JLabel[]{walletL, spentL, escrowL}) { l.setFont(l.getFont().deriveFont(Font.BOLD, 16f)); p.add(l); }
        p.add(UI.button("Deposit Money", () -> {
            client.deposit(UI.num(UI.ask(this, "Amount to deposit (TK):")));
            Store.save(); refresh(); UI.info(this, "Deposit successful!");
        }));
        return p;
    }

    /** Hire: the selected gig's price is moved from wallet to escrow */
    private void placeOrder() throws Exception {
        Gig g = Store.findGig(UI.selectedId(gigT));
        String req = UI.ask(this, "Describe your project requirement:");
        Order o = Store.placeOrder(client, g, req);
        refresh();
        UI.info(this, "Order " + o.getOrderId() + " placed. " + UI.money(g.getPrice()) + " is held in escrow.");
    }

    /** Asks for 1-5 stars + feedback and saves the review */
    private void leaveReview() throws Exception {
        Order o = Store.findOrder(UI.selectedId(orderT));
        Object r = JOptionPane.showInputDialog(this, "Rating (1-5 stars):", "Review",
                JOptionPane.QUESTION_MESSAGE, null, new Integer[]{5, 4, 3, 2, 1}, 5);
        if (r == null) throw new UI.Cancel();
        String comment = UI.ask(this, "Feedback:");
        Store.addReview(o, (Integer) r, comment);
        refresh(); UI.info(this, "Review saved. Thank you!");
    }

    /** Reloads every table and label from the Store */
    private void refresh() {
        double min = 0;
        try { min = Double.parseDouble(minField.getText().trim()); } catch (Exception e) { /* keep 0 */ }
        gigM.setRowCount(0);
        for (Gig g : Store.searchGigs(kwField.getText(), min)) {
            Freelancer f = Store.findFreelancer(g.getFreelancerEmail());
            gigM.addRow(new Object[]{g.getGigId(), g.getTitle(), g.getCategory(), g.getPrice(), g.getDeliveryDays(),
                    f == null ? "?" : f.getName(), f == null ? "-" : String.format("%.1f", f.getRatingScore())});
        }
        orderM.setRowCount(0);
        for (Order o : Store.orders) {
            if (!o.getClientEmail().equalsIgnoreCase(client.getEmail())) continue;
            Freelancer f = Store.findFreelancer(o.getFreelancerEmail());
            orderM.addRow(new Object[]{o.getOrderId(), o.getTitle(), f == null ? "?" : f.getName(), o.getAmount(),
                    o.getStatus(), o.isReviewed() ? "Yes" : "No"});
        }
        offerM.setRowCount(0);
        for (CustomOffer o : Store.offers) {
            if (o.getClientEmail().equalsIgnoreCase(client.getEmail()))
                offerM.addRow(new Object[]{o.getOfferId(), o.getFreelancerEmail(), o.getTitle(), o.getPrice(), o.getStatus()});
        }
        walletL.setText("Wallet Balance: " + UI.money(client.getWalletBalance()));
        spentL.setText("Total Spent: " + UI.money(client.getTotalSpent()));
        escrowL.setText("Active Escrow: " + UI.money(client.getActiveEscrow()));
        messagePanel.refresh();
    }
}