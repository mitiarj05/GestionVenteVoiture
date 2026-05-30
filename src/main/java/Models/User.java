package Models;

public class User {
    private String id;
    private String email;
    private String password;
    private String nom;
    private String role;

    public User(String id, String email, String password, String nom, String role) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.nom = nom;
        this.role = role;
    }

    // Getters
    public String getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getNom() { return nom; }
    public String getRole() { return role; }
}