import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static AuthenticationManager auth = new AuthenticationManager();
    static ArrayList<Gig> gigs = FileManager.loadGigs();
    static ArrayList<Order> orders = FileManager.loadOrders();
    static ArrayList<Review> reviews = FileManager.loadReviews();
    static ArrayList<Message> messages = NotificationManager.loadMessages();
    static ArrayList<CustomOffer> offers = NotificationManager.loadOffers();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Freelance Service Booking & Management System ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                System.out.print("Role (1=Client, 2=Freelancer): ");
                String r = sc.nextLine();
                String role = r.equals("1") ? "Client" : "Freelancer";
                System.out.print("Name: ");
                String name = sc.nextLine();
                System.out.print("Email: ");
                String email = sc.nextLine();
                System.out.print("Password (min 6 chars): ");
                String password = sc.nextLine();
                String skills = "";
                if (role.equals("Freelancer")) {
                    System.out.print("Skills (comma separated): ");
                    skills = sc.nextLine().replace("|", "/");
                }
                auth.register(role, name, email, password, skills);
            } else if (choice.equals("2")) {
                System.out.print("Email: ");
                String email = sc.nextLine();
                System.out.print("Password: ");
                String password = sc.nextLine();
                User user = auth.login(email, password);

                if (user instanceof Freelancer) {
                    freelancerMenu((Freelancer) user);
                } else if (user instanceof Client) {
                    clientMenu((Client) user);
                } else {
                    System.out.println("Invalid login credentials.");
                }
            } else if (choice.equals("3")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    static String nextGigId() {
        int max = 0;
        for (Gig g : gigs) {
            try {
                int n = Integer.parseInt(g.getId().substring(1));
                if (n > max) max = n;
            } catch (Exception e) {}
        }
        return "G" + (max + 1);
    }

    static String nextOrderId() {
        int max = 0;
        for (Order o : orders) {
            try {
                int n = Integer.parseInt(o.getOrderId().substring(1));
                if (n > max) max = n;
            } catch (Exception e) {}
        }
        return "O" + (max + 1);
    }

    static String nextOfferId() {
        int max = 0;
        for (CustomOffer o : offers) {
            try {
                int n = Integer.parseInt(o.getOfferId().substring(2));
                if (n > max) max = n;
            } catch (Exception e) {}
        }
        return "OF" + (max + 1);
    }

    static Gig findGig(String id, String freelancerId) throws GigNotFoundException {
        for (Gig g : gigs) {
            if (g.getId().equalsIgnoreCase(id) && (freelancerId == null || g.getFreelancerId().equals(freelancerId))) {
                return g;
            }
        }
        throw new GigNotFoundException("Gig not found: " + id);
    }

    static Order findOrder(String id) {
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(id)) return o;
        }
        return null;
    }

    static Freelancer findFreelancer(String id) {
        for (User u : auth.getUsers()) {
            if (u instanceof Freelancer && u.getUserId().equalsIgnoreCase(id)) {
                return (Freelancer) u;
            }
        }
        return null;
    }

    // --- Freelancer Menu ---
    static void freelancerMenu(Freelancer f) {
        while (true) {
            System.out.println("\n=== Freelancer Menu (" + f.getName() + ") ===");
            System.out.println("1. Create Gig");
            System.out.println("2. My Gigs");
            System.out.println("3. Edit Gig Price");
            System.out.println("4. Delete Gig");
            System.out.println("5. My Orders & Submit Work");
            System.out.println("6. View Custom Offers");
            System.out.println("7. Send Message to Client");
            System.out.println("8. View Inbox");
            System.out.println("9. Dashboard");
            System.out.println("10. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine();

            if (c.equals("1")) {
                try {
                    System.out.print("Title: ");
                    String title = sc.nextLine().replace("|", "/");
                    System.out.print("Category: ");
                    String category = sc.nextLine().replace("|", "/");
                    System.out.print("Price: ");
                    double price = Double.parseDouble(sc.nextLine());
                    System.out.print("Delivery (days): ");
                    int days = Integer.parseInt(sc.nextLine());

                    Gig g = f.createGig(nextGigId(), title, category, price, days);
                    gigs.add(g);
                    FileManager.saveGigs(gigs);
                    System.out.println("Gig created! ID: " + g.getId());
                } catch (Exception e) {
                    System.out.println("Please enter valid inputs.");
                }
            } else if (c.equals("2")) {
                boolean found = false;
                for (Gig g : gigs) {
                    if (g.getFreelancerId().equals(f.getUserId())) {
                        g.displayInfo();
                        found = true;
                    }
                }
                if (!found) System.out.println("You have no gigs yet.");
            } else if (c.equals("3")) {
                try {
                    System.out.print("Gig ID: ");
                    Gig g = findGig(sc.nextLine(), f.getUserId());
                    System.out.print("New price: ");
                    g.setPrice(Double.parseDouble(sc.nextLine()));
                    FileManager.saveGigs(gigs);
                    System.out.println("Gig updated.");
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else if (c.equals("4")) {
                try {
                    System.out.print("Gig ID: ");
                    Gig g = findGig(sc.nextLine(), f.getUserId());
                    gigs.remove(g);
                    FileManager.saveGigs(gigs);
                    System.out.println("Gig deleted.");
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else if (c.equals("5")) {
                boolean found = false;
                for (Order o : orders) {
                    if (o.getFreelancerId().equals(f.getUserId())) {
                        o.displayInfo();
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No orders yet.");
                    continue;
                }
                System.out.print("Enter Order ID to submit work (or press enter to skip): ");
                String oid = sc.nextLine();
                if (!oid.isEmpty()) {
                    Order o = findOrder(oid);
                    if (o != null && o.getFreelancerId().equals(f.getUserId())) {
                        try {
                            o.submitWork();
                            FileManager.saveOrders(orders);
                            System.out.println("Work submitted. Status: " + o.getStatus());
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        }
                    } else {
                        System.out.println("Invalid Order ID.");
                    }
                }
            } else if (c.equals("6")) {
                boolean found = false;
                for (CustomOffer off : offers) {
                    if (off.getFreelancerId().equals(f.getUserId())) {
                        off.displayOffer();
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No custom offers.");
                    continue;
                }
                System.out.print("Enter Offer ID to Accept (or press enter to skip): ");
                String oid = sc.nextLine();
                if (!oid.isEmpty()) {
                    for (CustomOffer off : offers) {
                        if (off.getOfferId().equalsIgnoreCase(oid) && off.getFreelancerId().equals(f.getUserId())) {
                            off.setStatus("ACCEPTED");
                            NotificationManager.saveOffers(offers);
                            // Convert offer into an active Order automatically
                            Order newOrder = new Order(nextOrderId(), off.getClientId(), f.getUserId(), "CUSTOM", 
                                                       off.getTitle(), off.getDescription(), off.getPrice(), OrderStatus.IN_PROGRESS, false);
                            orders.add(newOrder);
                            FileManager.saveOrders(orders);
                            System.out.println("Offer accepted and order created!");
                        }
                    }
                }
            } else if (c.equals("7")) {
                System.out.print("Client ID: ");
                String cid = sc.nextLine();
                System.out.print("Message: ");
                String text = sc.nextLine().replace("|", "/");
                String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                messages.add(new Message(f.getUserId(), cid, text, time));
                NotificationManager.saveMessages(messages);
                System.out.println("Message sent.");
            } else if (c.equals("8")) {
                System.out.println("=== Inbox ===");
                for (Message m : messages) {
                    if (m.getReceiverId().equals(f.getUserId())) {
                        m.displayMessage();
                    }
                }
            } else if (c.equals("9")) {
                f.displayDashboard();
            } else if (c.equals("10")) {
                return;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // --- Client Menu ---
    static void clientMenu(Client cl) {
        while (true) {
            System.out.println("\n=== Client Menu (" + cl.getName() + ") ===");
            System.out.println("1. View All Gigs");
            System.out.println("2. Search Gigs (Skill & Rating)");
            System.out.println("3. Place Order");
            System.out.println("4. My Orders & Cancel Order");
            System.out.println("5. Approve Work (Release Payment)");
            System.out.println("6. Leave Review & Rating");
            System.out.println("7. Send Custom Offer");
            System.out.println("8. Send Message to Freelancer");
            System.out.println("9. View Inbox");
            System.out.println("10. Add Money to Wallet");
            System.out.println("11. Dashboard");
            System.out.println("12. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine();

            if (c.equals("1")) {
                if (gigs.isEmpty()) System.out.println("No gigs available.");
                for (Gig g : gigs) g.displayInfo();
            } else if (c.equals("2")) {
                System.out.print("Skill keyword: ");
                String kw = sc.nextLine().trim().toLowerCase();
                System.out.print("Min rating (0 for any): ");
                double min = Double.parseDouble(sc.nextLine());
                boolean found = false;
                for (Gig g : gigs) {
                    Freelancer fr = findFreelancer(g.getFreelancerId());
                    double rating = (fr != null) ? fr.getRatingsScore() : 0;
                    String sk = (fr != null) ? fr.getSkillsList().toLowerCase() : "";
                    if ((sk.contains(kw) || g.getTitle().toLowerCase().contains(kw) || g.getCategory().toLowerCase().contains(kw)) && rating >= min) {
                        g.displayInfo();
                        System.out.println("   -> Seller Rating: " + rating + " Stars");
                        found = true;
                    }
                }
                if (!found) System.out.println("No matching gigs.");
            } else if (c.equals("3")) {
                try {
                    System.out.print("Gig ID: ");
                    Gig g = findGig(sc.nextLine(), null);
                    System.out.print("Project Requirement: ");
                    String req = sc.nextLine().replace("|", "/");
                    Freelancer fr = findFreelancer(g.getFreelancerId());
                    if (fr == null) {
                        System.out.println("Freelancer not found.");
                        continue;
                    }
                    cl.payForOrder(g.getPrice());
                    cl.addEscrow(g.getPrice());
                    fr.addPending(g.getPrice());

                    Order o = new Order(nextOrderId(), cl.getUserId(), fr.getUserId(), g.getId(), 
                                       g.getTitle(), req, g.getPrice(), OrderStatus.IN_PROGRESS, false);
                    orders.add(o);
                    FileManager.saveOrders(orders);
                    FileManager.saveAllUsers(auth.getUsers());
                    System.out.println("Order placed successfully! ID: " + o.getOrderId());
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else if (c.equals("4")) {
                boolean found = false;
                for (Order o : orders) {
                    if (o.getClientId().equals(cl.getUserId())) {
                        o.displayInfo();
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No orders.");
                    continue;
                }
                System.out.print("Enter Order ID to Cancel (or press enter to skip): ");
                String oid = sc.nextLine();
                if (!oid.isEmpty()) {
                    Order o = findOrder(oid);
                    if (o != null && o.getClientId().equals(cl.getUserId())) {
                        try {
                            o.cancelOrder();
                            cl.setWalletBalance(cl.getWalletBalance() + o.getAmount()); // Refund money
                            cl.addEscrow(-o.getAmount());
                            Freelancer fr = findFreelancer(o.getFreelancerId());
                            if (fr != null) fr.addPending(-o.getAmount());

                            FileManager.saveOrders(orders);
                            FileManager.saveAllUsers(auth.getUsers());
                            System.out.println("Order cancelled and money refunded to wallet.");
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        }
                    } else {
                        System.out.println("Invalid Order ID.");
                    }
                }
            } else if (c.equals("5")) {
                try {
                    System.out.print("Order ID: ");
                    Order o = findOrder(sc.nextLine());
                    if (o == null || !o.getClientId().equals(cl.getUserId())) {
                        System.out.println("Order not found.");
                        continue;
                    }
                    o.approve();
                    cl.releaseEscrow(o.getAmount());
                    Freelancer fr = findFreelancer(o.getFreelancerId());
                    if (fr != null) {
                        fr.releasePending(o.getAmount());
                    }
                    FileManager.saveOrders(orders);
                    FileManager.saveAllUsers(auth.getUsers());
                    System.out.println("Work approved! Funds released to freelancer.");
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else if (c.equals("6")) {
                try {
                    System.out.print("Order ID: ");
                    Order o = findOrder(sc.nextLine());
                    if (o == null || !o.getClientId().equals(cl.getUserId())) {
                        System.out.println("Order not found.");
                        continue;
                    }
                    if (o.getStatus() != OrderStatus.COMPLETED) {
                        System.out.println("Cannot review: Order not completed.");
                        continue;
                    }
                    if (o.isReviewed()) {
                        System.out.println("Already reviewed.");
                        continue;
                    }
                    System.out.print("Rating (1-5): ");
                    int rating = Integer.parseInt(sc.nextLine());
                    if (rating < 1 || rating > 5) {
                        System.out.println("Rating must be between 1 and 5.");
                        continue;
                    }
                    System.out.print("Feedback: ");
                    String comment = sc.nextLine().replace("|", "/");

                    Freelancer fr = findFreelancer(o.getFreelancerId());
                    if (fr != null) fr.updateRating(rating);

                    reviews.add(new Review(o.getOrderId(), cl.getUserId(), o.getFreelancerId(), rating, comment));
                    o.setReviewed(true);
                    FileManager.saveReviews(reviews);
                    FileManager.saveOrders(orders);
                    FileManager.saveAllUsers(auth.getUsers());
                    System.out.println("Review saved successfully.");
                } catch (Exception e) {
                    System.out.println("Please enter valid inputs.");
                }
            } else if (c.equals("7")) {
                try {
                    System.out.print("Freelancer ID: ");
                    String fid = sc.nextLine();
                    Freelancer fr = findFreelancer(fid);
                    if (fr == null) {
                        System.out.println("Freelancer not found.");
                        continue;
                    }
                    System.out.print("Offer Title: ");
                    String title = sc.nextLine().replace("|", "/");
                    System.out.print("Description: ");
                    String desc = sc.nextLine().replace("|", "/");
                    System.out.print("Price: ");
                    double price = Double.parseDouble(sc.nextLine());

                    CustomOffer offer = new CustomOffer(nextOfferId(), cl.getUserId(), fid, title, desc, price, "PENDING");
                    offers.add(offer);
                    NotificationManager.saveOffers(offers);
                    System.out.println("Custom offer sent successfully!");
                } catch (Exception e) {
                    System.out.println("Invalid input.");
                }
            } else if (c.equals("8")) {
                System.out.print("Freelancer ID: ");
                String fid = sc.nextLine();
                System.out.print("Message: ");
                String text = sc.nextLine().replace("|", "/");
                String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                messages.add(new Message(cl.getUserId(), fid, text, time));
                NotificationManager.saveMessages(messages);
                System.out.println("Message sent.");
            } else if (c.equals("9")) {
                System.out.println("=== Inbox ===");
                for (Message m : messages) {
                    if (m.getReceiverId().equals(cl.getUserId())) {
                        m.displayMessage();
                    }
                }
            } else if (c.equals("10")) {
                try {
                    System.out.print("Amount to deposit: ");
                    double amt = Double.parseDouble(sc.nextLine());
                    cl.deposit(amt);
                    FileManager.saveAllUsers(auth.getUsers());
                    System.out.println("Deposit successful!");
                } catch (Exception e) {
                    System.out.println("Invalid amount.");
                }
            } else if (c.equals("11")) {
                cl.displayDashboard();
            } else if (c.equals("12")) {
                return;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}