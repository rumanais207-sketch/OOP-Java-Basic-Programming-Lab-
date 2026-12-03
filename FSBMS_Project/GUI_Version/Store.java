import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Central in-memory data + business logic (login, orders, escrow, reviews...) shared by all screens */
public class Store {
    public static List<User> users = new ArrayList<>();
    public static List<Gig> gigs = new ArrayList<>();
    public static List<Order> orders = new ArrayList<>();
    public static List<Review> reviews = new ArrayList<>();
    public static List<CustomOffer> offers = new ArrayList<>();
    public static List<Message> messages = new ArrayList<>();

    private static double d(String s) { return Double.parseDouble(s); }

    /** Removes '|' and line breaks so records never break the file format */
    public static String clean(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").trim();
    }

    // ---------------- LOAD / SAVE ----------------

    /** Reads every data file into memory at startup */
    public static void load() {
        users.clear(); gigs.clear(); orders.clear(); reviews.clear(); offers.clear(); messages.clear();

        for (String line : FileManager.readLines("users.txt")) {
            String[] p = line.split("\\|", -1);
            try {
                if (p[0].equals("Client")) {
                    Client c = new Client(p[1], p[3], p[1], p[2]);
                    c.setFinancials(d(p[4]), d(p[5]), d(p[6]));
                    users.add(c);
                } else if (p[0].equals("Freelancer")) {
                    Freelancer f = new Freelancer(p[1], p[3], p[1], p[2], p[4]);
                    f.setStats(d(p[5]), d(p[6]), Integer.parseInt(p[7]), Integer.parseInt(p[8]));
                    users.add(f);
                }
            } catch (Exception e) { System.out.println("Skipped a broken user line."); }
        }
        for (String line : FileManager.readLines("gigs.txt")) {
            String[] p = line.split("\\|", -1);
            try { gigs.add(new Gig(p[0], p[1], p[2], p[3], d(p[4]), Integer.parseInt(p[5]))); }
            catch (Exception e) { System.out.println("Skipped a broken gig line."); }
        }
        for (String line : FileManager.readLines("orders.txt")) {
            String[] p = line.split("\\|", -1);
            try { orders.add(new Order(p[0], p[1], p[2], p[3], p[4], p[5], d(p[6]), p[7], Boolean.parseBoolean(p[8]))); }
            catch (Exception e) { System.out.println("Skipped a broken order line."); }
        }
        for (String line : FileManager.readLines("reviews.txt")) {
            String[] p = line.split("\\|", -1);
            try { reviews.add(new Review(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4])); }
            catch (Exception e) { System.out.println("Skipped a broken review line."); }
        }
        for (String line : FileManager.readLines("offers.txt")) {
            String[] p = line.split("\\|", -1);
            try { offers.add(new CustomOffer(p[0], p[1], p[2], p[3], p[4], d(p[5]), p[6])); }
            catch (Exception e) { System.out.println("Skipped a broken offer line."); }
        }
        for (String line : FileManager.readLines("messages.txt")) {
            String[] p = line.split("\\|", -1);
            try { messages.add(new Message(p[0], p[1], p[3], p[2])); }
            catch (Exception e) { System.out.println("Skipped a broken message line."); }
        }
    }

    /** Writes every list back to its file (called after each change) */
    public static void save() {
        List<String> l = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Client) {
                Client c = (Client) u;
                l.add(String.join("|", "Client", c.getEmail(), c.getPassword(), c.getName(),
                        "" + c.getWalletBalance(), "" + c.getTotalSpent(), "" + c.getActiveEscrow()));
            } else if (u instanceof Freelancer) {
                Freelancer f = (Freelancer) u;
                l.add(String.join("|", "Freelancer", f.getEmail(), f.getPassword(), f.getName(), f.getSkillList(),
                        "" + f.getTotalEarnings(), "" + f.getPendingEscrow(), "" + f.getRatingSum(), "" + f.getRatingCount()));
            }
        }
        FileManager.writeLines("users.txt", l);

        l = new ArrayList<>(); for (Gig g : gigs) l.add(g.toRecord()); FileManager.writeLines("gigs.txt", l);
        l = new ArrayList<>(); for (Order o : orders) l.add(o.toRecord()); FileManager.writeLines("orders.txt", l);
        l = new ArrayList<>(); for (Review r : reviews) l.add(r.toRecord()); FileManager.writeLines("reviews.txt", l);
        l = new ArrayList<>(); for (CustomOffer o : offers) l.add(o.toRecord()); FileManager.writeLines("offers.txt", l);
        l = new ArrayList<>(); for (Message m : messages) l.add(m.toRecord()); FileManager.writeLines("messages.txt", l);
    }

    // ---------------- FIND HELPERS ----------------

    public static User findUser(String email) {
        for (User u : users) if (u.getEmail().equalsIgnoreCase(email.trim())) return u;
        return null;
    }
    public static Client findClient(String email) {
        User u = findUser(email); return (u instanceof Client) ? (Client) u : null;
    }
    public static Freelancer findFreelancer(String email) {
        User u = findUser(email); return (u instanceof Freelancer) ? (Freelancer) u : null;
    }
    public static Gig findGig(String id) {
        for (Gig g : gigs) if (g.getGigId().equals(id)) return g;
        throw new IllegalStateException("Gig not found: " + id);
    }
    public static Order findOrder(String id) {
        for (Order o : orders) if (o.getOrderId().equals(id)) return o;
        throw new IllegalStateException("Order not found: " + id);
    }
    public static CustomOffer findOffer(String id) {
        for (CustomOffer o : offers) if (o.getOfferId().equals(id)) return o;
        throw new IllegalStateException("Offer not found: " + id);
    }

    /** Next numeric part of an ID such as G1, G2, O3 */
    private static int num(String id) {
        try { return Integer.parseInt(id.substring(1)); } catch (Exception e) { return 0; }
    }

    // ---------------- AUTHENTICATION ----------------

    /** Returns null on success, otherwise the error message */
    public static String register(String role, String name, String email, String password, String skills) {
        name = clean(name); email = clean(email); skills = clean(skills);
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) return "Please fill all required fields.";
        if (!email.contains("@")) return "Please enter a valid email.";
        if (password.length() < 6 || password.contains("|")) return "Password must be at least 6 characters and must not contain '|'.";
        if (findUser(email) != null) return "This email is already registered.";
        if (role.equals("Client")) users.add(new Client(email, name, email, password));
        else users.add(new Freelancer(email, name, email, password, skills));
        save();
        return null;
    }

    /** Returns the matching user or null (email, password and role must all match) */
    public static User login(String email, String password, String role) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getPassword().equals(password)
                    && u.getRole().equalsIgnoreCase(role)) return u;
        }
        return null;
    }

    // ---------------- GIGS ----------------

    /** Freelancer publishes a new gig */
    public static Gig createGig(Freelancer f, String title, String category, double price, int days) {
        title = clean(title); category = clean(category);
        if (title.isEmpty() || category.isEmpty()) throw new IllegalArgumentException("Title and category are required.");
        if (price <= 0 || days <= 0) throw new IllegalArgumentException("Price and delivery days must be positive.");
        int max = 0; for (Gig g : gigs) max = Math.max(max, num(g.getGigId()));
        Gig g = new Gig("G" + (max + 1), f.getEmail(), title, category, price, days);
        gigs.add(g); save();
        return g;
    }

    /** Search by keyword (title/category/skills) and minimum seller rating */
    public static List<Gig> searchGigs(String keyword, double minRating) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Gig> result = new ArrayList<>();
        for (Gig g : gigs) {
            Freelancer f = findFreelancer(g.getFreelancerEmail());
            double rating = f == null ? 0 : f.getRatingScore();
            String skills = f == null ? "" : f.getSkillList().toLowerCase();
            boolean match = k.isEmpty() || g.getTitle().toLowerCase().contains(k)
                    || g.getCategory().toLowerCase().contains(k) || skills.contains(k);
            if (match && rating >= minRating) result.add(g);
        }
        return result;
    }

    // ---------------- ORDERS + ESCROW ----------------

    private static Order newOrder(Client c, Freelancer f, String gigId, String title, String req, double price)
            throws InsufficientFundsException {
        c.holdEscrow(price);          // wallet -> escrow
        f.addPending(price);          // seller sees pending funds
        int max = 0; for (Order o : orders) max = Math.max(max, num(o.getOrderId()));
        Order o = new Order("O" + (max + 1), c.getEmail(), f.getEmail(), gigId, title, clean(req), price, Order.IN_PROGRESS, false);
        orders.add(o); save();
        return o;
    }

    /** Client hires a freelancer: money is held in escrow */
    public static Order placeOrder(Client c, Gig g, String requirement) throws InsufficientFundsException {
        Freelancer f = findFreelancer(g.getFreelancerEmail());
        if (f == null) throw new IllegalStateException("Seller not found.");
        return newOrder(c, f, g.getGigId(), g.getTitle(), requirement, g.getPrice());
    }

    /** Freelancer submits the finished work */
    public static void submitWork(Order o) throws OrderStateTransitionException {
        o.submitWork(); save();
    }

    /** Client approves: escrow is released to the freelancer */
    public static void approveOrder(Order o) throws OrderStateTransitionException {
        o.approve();
        Client c = findClient(o.getClientEmail());
        Freelancer f = findFreelancer(o.getFreelancerEmail());
        if (c != null) c.releaseEscrow(o.getAmount());
        if (f != null) f.releasePending(o.getAmount());
        save();
    }

    /** Client cancels: escrow is refunded to the wallet */
    public static void cancelOrder(Order o) throws OrderStateTransitionException {
        o.cancel();
        Client c = findClient(o.getClientEmail());
        Freelancer f = findFreelancer(o.getFreelancerEmail());
        if (c != null) c.refundEscrow(o.getAmount());
        if (f != null) f.removePending(o.getAmount());
        save();
    }

    // ---------------- REVIEWS ----------------

    /** Saves a review and updates the freelancer's average rating */
    public static void addReview(Order o, int rating, String comment) {
        if (!Order.COMPLETED.equals(o.getStatus())) throw new IllegalStateException("You can review only completed orders.");
        if (o.isReviewed()) throw new IllegalStateException("This order is already reviewed.");
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be between 1 and 5.");
        Freelancer f = findFreelancer(o.getFreelancerEmail());
        if (f != null) f.addRating(rating);
        reviews.add(new Review(o.getOrderId(), o.getClientEmail(), o.getFreelancerEmail(), rating, clean(comment)));
        o.setReviewed(true);
        save();
    }

    // ---------------- CUSTOM OFFERS ----------------

    /** Client sends a custom offer to a freelancer */
    public static void sendOffer(Client c, String freelancerEmail, String title, String desc, double price) {
        if (findFreelancer(freelancerEmail) == null) throw new IllegalArgumentException("No freelancer found with this email.");
        if (clean(title).isEmpty() || price <= 0) throw new IllegalArgumentException("Title and a positive price are required.");
        int max = 0; for (CustomOffer o : offers) max = Math.max(max, num(o.getOfferId()));
        offers.add(new CustomOffer("F" + (max + 1), c.getEmail(), freelancerEmail.trim(), clean(title), clean(desc), price, "PENDING"));
        save();
    }

    /** Freelancer accepts: an order is created and the client's money goes to escrow */
    public static Order acceptOffer(CustomOffer off) throws InsufficientFundsException {
        if (!"PENDING".equals(off.getStatus())) throw new IllegalStateException("This offer is already accepted.");
        Client c = findClient(off.getClientEmail());
        Freelancer f = findFreelancer(off.getFreelancerEmail());
        if (c == null || f == null) throw new IllegalStateException("User not found.");
        Order o = newOrder(c, f, "CUSTOM", off.getTitle(), off.getDescription(), off.getPrice());
        off.setStatus("ACCEPTED");
        save();
        return o;
    }

    // ---------------- MESSAGES ----------------

    /** Sends a direct message to another registered user */
    public static void sendMessage(String from, String to, String text) {
        if (findUser(to) == null) throw new IllegalArgumentException("No user found with this email.");
        if (clean(text).isEmpty()) throw new IllegalArgumentException("Message cannot be empty.");
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        messages.add(new Message(from, to.trim(), clean(text), time));
        save();
    }
}
