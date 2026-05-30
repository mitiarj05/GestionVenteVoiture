package Models;

public class Client {
    private String idcli;
    private String nom;
    private String mail;
    private String telephone;

    // Constructeur vide (obligatoire dans certains contextes comme JDBC, Hibernate, etc.)
    public Client() {
    }

    public Client(String idcli, String nom, String mail) {
        this(idcli, nom, mail, null);
    }

    public Client(String idcli, String nom, String mail, String tel) {
        this.idcli = idcli;
        this.nom = nom;
        this.mail = mail;
        this.telephone = tel;
    }

    // Getters et Setters
    public String getIdcli() { return idcli; }
    public void setIdcli(String idcli) { this.idcli = idcli; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }


}
