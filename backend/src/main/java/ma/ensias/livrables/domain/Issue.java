package ma.ensias.livrables.domain;

import jakarta.persistence.*;
import ma.ensias.livrables.domain.enums.PrioriteIssue;
import ma.ensias.livrables.domain.enums.StatutIssue;

import java.time.Instant;
import java.util.UUID;

/**
 * Issue (incident / blocage / tache) declaree sur un projet.
 * UML : Issues (id, titre, description, type, priorite, statut,
 *       dateCreation, dateResolution).
 * MLD : table ISSUE.
 */
@Entity
@Table(name = "issue")
public class Issue {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 50)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PrioriteIssue priorite = PrioriteIssue.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatutIssue statut = StatutIssue.OPEN;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation = Instant.now();

    @Column(name = "date_resolution")
    private Instant dateResolution;

    /** Projet concerne par l'issue. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id")
    private Projet projet;

    /** Utilisateur ayant declare l'issue. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declarant_id")
    private Utilisateur declarant;

    public Issue() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public PrioriteIssue getPriorite() {
        return priorite;
    }

    public void setPriorite(PrioriteIssue priorite) {
        this.priorite = priorite;
    }

    public StatutIssue getStatut() {
        return statut;
    }

    public void setStatut(StatutIssue statut) {
        this.statut = statut;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Instant getDateResolution() {
        return dateResolution;
    }

    public void setDateResolution(Instant dateResolution) {
        this.dateResolution = dateResolution;
    }

    public Projet getProjet() {
        return projet;
    }

    public void setProjet(Projet projet) {
        this.projet = projet;
    }

    public Utilisateur getDeclarant() {
        return declarant;
    }

    public void setDeclarant(Utilisateur declarant) {
        this.declarant = declarant;
    }
}
