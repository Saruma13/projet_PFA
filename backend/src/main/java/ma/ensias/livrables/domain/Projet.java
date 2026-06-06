package ma.ensias.livrables.domain;

import jakarta.persistence.*;
import ma.ensias.livrables.domain.enums.StatutProjet;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Projet academique encadre, rattache a une promotion.
 * UML : Projet (id, nom, description, dateDebut, dateFin, statut).
 * MLD : table PROJET.
 */
@Entity
@Table(name = "projet")
public class Projet {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutProjet statut = StatutProjet.EN_COURS;

    /** Promotion a laquelle le projet est rattache. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    /** Encadrant responsable du projet (Utilisateur de role ENCADRANT). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Utilisateur encadrant;

    public Projet() {
    }

    public Projet(String nom, String description, StatutProjet statut) {
        this.nom = nom;
        this.description = description;
        this.statut = statut;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutProjet getStatut() {
        return statut;
    }

    public void setStatut(StatutProjet statut) {
        this.statut = statut;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    public Utilisateur getEncadrant() {
        return encadrant;
    }

    public void setEncadrant(Utilisateur encadrant) {
        this.encadrant = encadrant;
    }
}
