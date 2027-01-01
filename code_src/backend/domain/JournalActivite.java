package ma.ensias.livrables.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Journal d'activite : trace les actions realisees sur la plateforme.
 * UML : JournalActivite (id, action, date, details).
 * MLD : table JOURNAL_ACTIVITE.
 */
@Entity
@Table(name = "journal_activite")
public class JournalActivite {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(length = 200)
    private String action;

    @Column(name = "date", nullable = false)
    private Instant date = Instant.now();

    @Column(columnDefinition = "TEXT")
    private String details;

    /** Utilisateur ayant declenche l'action. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    public JournalActivite() {
    }

    public JournalActivite(String action, String details, Utilisateur utilisateur) {
        this.action = action;
        this.details = details;
        this.utilisateur = utilisateur;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Instant getDate() {
        return date;
    }

    public void setDate(Instant date) {
        this.date = date;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
