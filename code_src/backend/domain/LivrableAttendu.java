package ma.ensias.livrables.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Livrable attendu pour un projet (avec sa date limite).
 * UML : LivrableAttendu (id, nom, dateLimite, typesFichierAcceptes).
 * MLD : table LIVRABLE_ATTENDU.
 */
@Entity
@Table(name = "livrable_attendu")
public class LivrableAttendu {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(name = "date_limite")
    private LocalDate dateLimite;

    /** Date de lancement / d'ouverture du livrable (maquette admin). */
    @Column(name = "date_lancement")
    private LocalDate dateLancement;

    /** Liste des extensions acceptees, ex: "pdf,docx,zip". */
    @Column(name = "types_fichier_acceptes", length = 200)
    private String typesFichierAcceptes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id")
    private Projet projet;

    public LivrableAttendu() {
    }

    public LivrableAttendu(String nom, LocalDate dateLimite, String typesFichierAcceptes) {
        this.nom = nom;
        this.dateLimite = dateLimite;
        this.typesFichierAcceptes = typesFichierAcceptes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public LocalDate getDateLimite() {
        return dateLimite;
    }

    public void setDateLimite(LocalDate dateLimite) {
        this.dateLimite = dateLimite;
    }

    public LocalDate getDateLancement() {
        return dateLancement;
    }

    public void setDateLancement(LocalDate dateLancement) {
        this.dateLancement = dateLancement;
    }

    public String getTypesFichierAcceptes() {
        return typesFichierAcceptes;
    }

    public void setTypesFichierAcceptes(String typesFichierAcceptes) {
        this.typesFichierAcceptes = typesFichierAcceptes;
    }

    public Projet getProjet() {
        return projet;
    }

    public void setProjet(Projet projet) {
        this.projet = projet;
    }
}
