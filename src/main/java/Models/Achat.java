package Models;

public class Achat {
    private String numachat;
    private String idcli;
    private String ldvoit;
    private java.util.Date date; // 👈 précis ici
    private int qte;

    public Achat() {}

    public Achat(String numachat, String idcli, String ldvoit, java.util.Date date, int qte) {
        this.numachat = numachat;
        this.idcli = idcli;
        this.ldvoit = ldvoit;
        this.date = date;
        this.qte = qte;
    }

    public String getNumachat() {
        return numachat;
    }

    public void setNumachat(String numachat) {
        this.numachat = numachat;
    }

    public String getIdcli() {
        return idcli;
    }

    public void setIdcli(String idcli) {
        this.idcli = idcli;
    }

    public String getLdvoit() {
        return ldvoit;
    }

    public void setLdvoit(String ldvoit) {
        this.ldvoit = ldvoit;
    }

    public java.util.Date getDate() {
        return date;
    }

    public void setDate(java.util.Date date) {
        this.date = date;
    }

    public int getQte() {
        return qte;
    }

    public void setQte(int qte) {
        this.qte = qte;
    }
}
