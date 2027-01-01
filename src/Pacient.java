import java.time.LocalDate;

// Clase del modelo: los datos de un paciente.
public class Pacient {
    private final String nom;
    private final String cognom;
    private final LocalDate dataNaixement;
    private final String ciutat;
    private final String dniNie;

    public Pacient(String nom, String cognom, LocalDate dataNaixement, String ciutat, String dniNie) {
        this.nom = nom;
        this.cognom = cognom;
        this.dataNaixement = dataNaixement;
        this.ciutat = ciutat;
        this.dniNie = dniNie;
    }

    public String getNom() { return nom; }
    public String getCognom() { return cognom; }
    public LocalDate getDataNaixement() { return dataNaixement; }
    public String getCiutat() { return ciutat; }
    public String getDniNie() { return dniNie; }
}

