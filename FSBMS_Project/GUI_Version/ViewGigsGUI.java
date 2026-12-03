import javax.swing.*;
import java.awt.*;

/** View available gigs window */
public class ViewGigsGUI extends JFrame {

    /** Constructor to view gigs */
    public ViewGigsGUI() {
        setTitle("Available Gigs");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        
        // Simulating loading gigs from FileManager or array
        listModel.addElement("Web Development - $100 (5 Days)");
        listModel.addElement("Logo Design - $50 (2 Days)");

        JList<String> gigList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(gigList);

        JButton orderButton = new JButton("Place Order");
        orderButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(null, "Order placed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        add(scrollPane, BorderLayout.CENTER);
        add(orderButton, BorderLayout.SOUTH);
        setVisible(true);
    }
}