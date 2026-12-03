import java.io.*;
import java.util.ArrayList;

public class NotificationManager {
    private static final String MESSAGES_FILE = "messages.txt";
    private static final String OFFERS_FILE = "offers.txt";

    // --- Message Persistence ---
    public static void saveMessages(ArrayList<Message> messages) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(MESSAGES_FILE))) {
            for (Message m : messages) {
                bw.write(m.getSenderId() + "|" + m.getReceiverId() + "|" + m.getMessageText() + "|" + m.getTimestamp());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }
    }

    public static ArrayList<Message> loadMessages() {
        ArrayList<Message> messages = new ArrayList<>();
        File file = new File(MESSAGES_FILE);
        if (!file.exists()) return messages;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 4) continue;
                messages.add(new Message(p[0], p[1], p[2], p[3]));
            }
        } catch (IOException e) {
            System.out.println("Error loading messages: " + e.getMessage());
        }
        return messages;
    }

    // --- Custom Offer Persistence ---
    public static void saveOffers(ArrayList<CustomOffer> offers) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(OFFERS_FILE))) {
            for (CustomOffer o : offers) {
                bw.write(o.getOfferId() + "|" + o.getClientId() + "|" + o.getFreelancerId() + "|" + 
                         o.getTitle() + "|" + o.getDescription() + "|" + o.getPrice() + "|" + o.getStatus());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving offers: " + e.getMessage());
        }
    }

    public static ArrayList<CustomOffer> loadOffers() {
        ArrayList<CustomOffer> offers = new ArrayList<>();
        File file = new File(OFFERS_FILE);
        if (!file.exists()) return offers;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 7) continue;
                try {
                    double price = Double.parseDouble(p[5]);
                    offers.add(new CustomOffer(p[0], p[1], p[2], p[3], p[4], price, p[6]));
                } catch (NumberFormatException e) {
                    // Skip malformed lines
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading offers: " + e.getMessage());
        }
        return offers;
    }
}