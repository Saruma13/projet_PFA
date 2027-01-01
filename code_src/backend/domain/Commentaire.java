package ma.ensias.livrables.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Commentaire laisse par un encadrant sur une soumission de livrable.
 * UML : Commentaire (id, contenu, dateCreation).
 * MLD : table COMMENTAIRE.
 */
@Entity
@Table(name = "commentaire")
public class Commentaire {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation = Instant.now();

    /** Encadrant auteur du commentaire. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Utilisateur encadrant;

    /** Soumission concernee par le commentaire. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soumission_id")
    private SoumissionLivrable soumission;

    public Commentaire() {
    }

    public Commentaire(String contenu) {
        this.contenu = contenu;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Utilisateur getEncadrant() {
        return encadrant;
    }

    public void setEncadrant(Utilisateur encadrant) {
        this.encadrant = encadrant;
    }

    public SoumissionLivrable getSoumission() {
        return soumission;
    }

    public void setSoumission(SoumissionLivrable soumission) {
        this.soumission = soumission;
    }
}
