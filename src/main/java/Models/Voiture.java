package Models;

public class Voiture {
    private String idvoit;
    private String design;
    private int prix;
    private int nombre;

    // ✅ Constructeur vide (utile pour les frameworks ou initialisation manuelle)
    public Voiture() {
    }

    // ✅ Constructeur avec paramètres
    public Voiture(String idvoit, String design, int prix, int nombre) {
        this.idvoit = idvoit;
        this.design = design;
        this.prix = prix;
        this.nombre = nombre;
    }

    // ✅ Getters et Setters
    public String getIdvoit() {
        return idvoit;
    }

    public void setIdvoit(String idvoit) {
        this.idvoit = idvoit;
    }

    public String getDesign() {
        return design;
    }

    public void setDesign(String design) {
        this.design = design;
    }

    public int getPrix() {
        return prix;
    }

    public void setPrix(int prix) {
        this.prix = prix;
    }

    public int getNombre() {
        return nombre;
    }

    public void setNombre(int nombre) {
        this.nombre = nombre;
    }
}
