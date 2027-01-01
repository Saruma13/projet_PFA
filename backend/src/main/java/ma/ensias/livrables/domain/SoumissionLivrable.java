package ma.ensias.livrables.domain;

import jakarta.persistence.*;
import ma.ensias.livrables.domain.enums.StatutLivrable;

import java.time.Instant;
import java.util.UUID;

/**
 * Soumission d'un livrable par un etudiant (avec versionnement).
 * UML : SoumissionLivrable (id, fichierUrl, numeroVersion, dateDepot,
 *       statut, motifRejet, commentaireEtudiant).
 * MLD : table SOUMISSION_LIVRABLE.
 */
@Entity
@Table(name = "soumission_livrable")
public class SoumissionLivrable {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(name = "fichier_url", length = 500)
    private String fichierUrl;

    @Column(name = "numero_version", nullable = false)
    private Integer numeroVersion = 1;

    @Column(name = "date_depot")
    private Instant dateDepot = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutLivrable statut = StatutLivrable.SOUMIS;

    @Column(name = "motif_rejet", columnDefinition = "TEXT")
    private String motifRejet;

    @Column(name = "commentaire_etudiant", columnDefinition = "TEXT")
    private String commentaireEtudiant;

    /** Livrable attendu auquel cette soumission repond. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livrable_attendu_id")
    private LivrableAttendu livrableAttendu;

    /** Etudiant ayant effectue la soumission. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id")
    private Utilisateur etudiant;

    public SoumissionLivrable() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFichierUrl() {
        return fichierUrl;
    }

    public void setFichierUrl(String fichierUrl) {
        this.fichierUrl = fichierUrl;
    }

    public Integer getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(Integer numeroVersion) {
        this.numeroVersion = numeroVersion;
    }

    public Instant getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(Instant dateDepot) {
        this.dateDepot = dateDepot;
    }

    public StatutLivrable getStatut() {
        return statut;
    }

    public void setStatut(StatutLivrable statut) {
        this.statut = statut;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public String getCommentaireEtudiant() {
        return commentaireEtudiant;
    }

    public void setCommentaireEtudiant(String commentaireEtudiant) {
        this.commentaireEtudiant = commentaireEtudiant;
    }

    public LivrableAttendu getLivrableAttendu() {
        return livrableAttendu;
    }

    public void setLivrableAttendu(LivrableAttendu livrableAttendu) {
        this.livrableAttendu = livrableAttendu;
    }

    public Utilisateur getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Utilisateur etudiant) {
        this.etudiant = etudiant;
    }
}
