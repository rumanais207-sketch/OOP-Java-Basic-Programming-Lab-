import java.io.*;
import java.util.ArrayList;

public class FileManager {
    private static final String USERS_FILE = "users.txt";
    private static final String GIGS_FILE = "gigs.txt";
    private static final String ORDERS_FILE = "orders.txt";
    private static final String REVIEWS_FILE = "reviews.txt";

    public static void saveAllUsers(ArrayList<User> users) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) {
                String extra = "";
                double balance = 0, earned = 0, pending = 0, spent = 0, escrow = 0, rating = 0;
                if (u instanceof Freelancer) {
                    Freelancer f = (Freelancer) u;
                    extra = f.getSkillsList();
                    earned = f.getTotalEarnings();
                    pending = f.getPendingEscrow();
                    rating = f.getRatingsScore();
                } else if (u instanceof Client) {
                    Client c = (Client) u;
                    balance = c.getWalletBalance();
                    spent = c.getTotalSpent();
                    escrow = c.getActiveEscrow();
                }
                bw.write(u.getUserId() + "|" + u.getName() + "|" + u.getEmail() + "|" +
                         u.getPassword() + "|" + u.getRole() + "|" + extra + "|" +
                         balance + "|" + earned + "|" + pending + "|" + spent + "|" + escrow + "|" + rating);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) return users;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 5) continue;
                try {
                    if (p[4].equals("Client")) {
                        Client c = new Client(p[0], p[1], p[2], p[3]);
                        if (p.length >= 11) {
                            c.setWalletBalance(Double.parseDouble(p[6]));
                            c.setFinancials(Double.parseDouble(p[9]), Double.parseDouble(p[10]));
                        }
                        users.add(c);
                    } else if (p[4].equals("Freelancer")) {
                        String skills = p.length >= 6 ? p[5] : "";
                        Freelancer f = new Freelancer(p[0], p[1], p[2], p[3], skills);
                        if (p.length >= 12) {
                            f.restore(Double.parseDouble(p[7]), Double.parseDouble(p[8]), Double.parseDouble(p[11]));
                        }
                        users.add(f);
                    }
                } catch (Exception e) {
                    System.out.println("Skipped a broken user line.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    public static void saveGigs(ArrayList<Gig> gigs) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(GIGS_FILE))) {
            for (Gig g : gigs) {
                bw.write(g.getId() + "|" + g.getTitle() + "|" + g.getCategory() + "|" +
                         g.getPrice() + "|" + g.getDeliveryDays() + "|" + g.getFreelancerId() + "|" + g.getFreelancerName());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving gigs: " + e.getMessage());
        }
    }

    public static ArrayList<Gig> loadGigs() {
        ArrayList<Gig> gigs = new ArrayList<>();
        File file = new File(GIGS_FILE);
        if (!file.exists()) return gigs;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 7) continue;
                try {
                    gigs.add(new Gig(p[0], p[1], p[2], Double.parseDouble(p[3]), Integer.parseInt(p[4]), p[5], p[6]));
                } catch (Exception e) {
                    System.out.println("Skipped a broken gig line.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading gigs: " + e.getMessage());
        }
        return gigs;
    }

    public static void saveOrders(ArrayList<Order> orders) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ORDERS_FILE))) {
            for (Order o : orders) {
                bw.write(o.getOrderId() + "|" + o.getClientId() + "|" + o.getFreelancerId() + "|" +
                         o.getGigId() + "|" + o.getGigTitle() + "|" + o.getAmount() + "|" +
                         o.getStatus() + "|" + o.getRequirement() + "|" + o.isReviewed());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving orders: " + e.getMessage());
        }
    }

    public static ArrayList<Order> loadOrders() {
        ArrayList<Order> orders = new ArrayList<>();
        File file = new File(ORDERS_FILE);
        if (!file.exists()) return orders;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 9) continue;
                try {
                    boolean rev = Boolean.parseBoolean(p[8]);
                    orders.add(new Order(p[0], p[1], p[2], p[3], p[4], p[7], Double.parseDouble(p[5]), OrderStatus.valueOf(p[6]), rev));
                } catch (Exception e) {
                    System.out.println("Skipped a broken order line.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }
        return orders;
    }

    public static void saveReviews(ArrayList<Review> reviews) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(REVIEWS_FILE))) {
            for (Review r : reviews) {
                bw.write(r.getOrderId() + "|" + r.getClientId() + "|" + r.getFreelancerId() + "|" + r.getRating() + "|" + r.getComment());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reviews: " + e.getMessage());
        }
    }

    public static ArrayList<Review> loadReviews() {
        ArrayList<Review> reviews = new ArrayList<>();
        File file = new File(REVIEWS_FILE);
        if (!file.exists()) return reviews;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 5) continue;
                try {
                    reviews.add(new Review(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4]));
                } catch (Exception e) {
                    System.out.println("Skipped a broken review line.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reviews: " + e.getMessage());
        }
        return reviews;
    }
}