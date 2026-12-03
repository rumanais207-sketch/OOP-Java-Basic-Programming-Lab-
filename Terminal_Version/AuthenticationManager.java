import java.util.ArrayList;

public class AuthenticationManager {
    private ArrayList<User> users;

    public AuthenticationManager() {
        users = FileManager.loadUsers();
    }

    public ArrayList<User> getUsers() { return users; }

    public boolean register(String role, String name, String email, String password, String skills) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                System.out.println("Email already exists.");
                return false;
            }
        }
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters.");
            return false;
        }

        String id = (role.equals("Client") ? "C" : "F") + (users.size() + 1);
        User newUser;
        if (role.equals("Client")) {
            newUser = new Client(id, name, email, password);
        } else {
            newUser = new Freelancer(id, name, email, password, skills);
        }

        users.add(newUser);
        FileManager.saveAllUsers(users);
        System.out.println("Registration successful!");
        return true;
    }

    public User login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
                return u;
            }
        }
        System.out.println("Invalid email or password.");
        return null;
    }
}