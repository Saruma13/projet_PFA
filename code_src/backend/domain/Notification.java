package ma.ensias.livrables.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Notification envoyee a un utilisateur.
 * UML : Notifications (id, message, typeEvenement, dateEnvoi, estLue).
 * MLD : table NOTIFICATION.
 */
@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "type_evenement", length = 80)
    private String typeEvenement;

    @Column(name = "date_envoi", nullable = false)
    private Instant dateEnvoi = Instant.now();

    @Column(name = "est_lue", nullable = false)
    private boolean estLue = false;

    /** Utilisateur destinataire de la notification. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id")
    private Utilisateur destinataire;

    public Notification() {
    }

    public Notification(String message, String typeEvenement, Utilisateur destinataire) {
        this.message = message;
        this.typeEvenement = typeEvenement;
        this.destinataire = destinataire;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTypeEvenement() {
        return typeEvenement;
    }

    public void setTypeEvenement(String typeEvenement) {
        this.typeEvenement = typeEvenement;
    }

    public Instant getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(Instant dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    public boolean isEstLue() {
        return estLue;
    }

    public void setEstLue(boolean estLue) {
        this.estLue = estLue;
    }

    public Utilisateur getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(Utilisateur destinataire) {
        this.destinataire = destinataire;
    }
}
