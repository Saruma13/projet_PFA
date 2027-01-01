package ma.ensias.livrables.domain;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * Promotion academique (ex: "2GINF - 2024/2025").
 * UML : Promotion (id, libelle, anneeAcademique).
 */
@Entity
@Table(name = "promotion")
public class Promotion {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false, length = 100)
    private String libelle;

    @Column(name = "annee_academique", nullable = false)
    private Integer anneeAcademique;

    public Promotion() {
    }

    public Promotion(String libelle, Integer anneeAcademique) {
        this.libelle = libelle;
        this.anneeAcademique = anneeAcademique;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public Integer getAnneeAcademique() {
        return anneeAcademique;
    }

    public void setAnneeAcademique(Integer anneeAcademique) {
        this.anneeAcademique = anneeAcademique;
    }
}
