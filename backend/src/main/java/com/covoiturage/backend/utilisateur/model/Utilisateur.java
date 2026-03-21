package com.covoiturage.backend.utilisateur.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entité JPA représentant un utilisateur de l'application de covoiturage.
 * 
 * Un utilisateur peut agir soit comme conducteur (celui qui publie des
 * annonces), soit comme passager (celui qui réserve des places dans les
 * annonces). Le même utilisateur peut alterner entre ces deux rôles selon les
 * trajets.
 * 
 * @see com.covoiturage.backend.annonce.model.Annonce
 * @see com.covoiturage.backend.reservation.model.Reservation
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    /**
     * Identifiant unique de l'utilisateur. Généré automatiquement par la base
     * de données.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom de famille de l'utilisateur. Ce champ est obligatoire et ne peut pas
     * être nul.
     */
    @Column(nullable = false)
    @NotBlank(message = "Erreur: Le nom est obligatoire.")
    private String nom;

    /**
     * Prénom de l'utilisateur. Ce champ est obligatoire et ne peut pas être
     * nul.
     */
    @Column(nullable = false)
    @NotBlank(message = "Erreur: Le prénom est obligatoire.")
    private String prenom;

    /**
     * Adresse email de l'utilisateur. Ce champ doit être unique dans la base de
     * données et ne peut pas être nul. Il sert d'identifiant principal pour
     * l'utilisateur.
     */
    @Column(name = "email", unique = true, nullable = false)
    @NotBlank(message = "Erreur: Le courriel est obligatoire.")
    @Email(message = "Erreur: Le format de l'adresse courriel est invalide.")
    private String email;

    @Column(name = "mot_de_passe", nullable = false)
    @NotBlank(message = "Erreur: Le mot de passe est obligatoire.")
    private String motDePasse;

    
    @Column(name = "nom_utilisateur", unique = true, nullable = false)
    @NotBlank(message = "Erreur: Le nom d'utilisateur est obligatoire.")
    private String nomUtilisateur;
    /**
     * Constructeur par défaut requis par JPA. Ne doit pas être utilisé
     * directement dans le code métier.
     */
    public Utilisateur() {
        // Constructeur par défaut requis par JPA
    }

    /**
     * Construit un nouvel utilisateur avec les informations fournies.
     * 
     * @param prenom     le prénom de l'utilisateur
     * @param nom        le nom de famille de l'utilisateur
     * @param email      l'adresse email unique de l'utilisateur
     * @param motDePasse le mot de passe de l'utilisateur
     */
    public Utilisateur(String prenom, String nom, String email,
         String motDePasse, String nomUtilisateur) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.nomUtilisateur = nomUtilisateur;
    }

    public Utilisateur(String prenom, String nom, String email) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
    }

    /**
     * Retourne l'identifiant unique de l'utilisateur.
     * 
     * @return l'identifiant de l'utilisateur, ou null si l'entité n'a pas
     *         encore été persistée
     */
    public Long getId() {
        return id;
    }

    /**
     * Retourne le nom de famille de l'utilisateur.
     * 
     * @return le nom de l'utilisateur
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne le prénom de l'utilisateur.
     * 
     * @return le prénom de l'utilisateur
     */
    public String getPrenom() {
        return prenom;
    }

    /**
     * Retourne l'adresse email de l'utilisateur.
     * 
     * @return l'email de l'utilisateur
     */
    public String getEmail() {
        return email;
    }

    /**
     * Modifie l'identifiant de l'utilisateur. Cette méthode est principalement
     * utilisée dans les tests.
     * 
     * @param id le nouvel identifiant
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Modifie le nom de famille de l'utilisateur.
     * 
     * @param nom le nouveau nom
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * Modifie le prénom de l'utilisateur.
     * 
     * @param prenom le nouveau prénom
     */
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    /**
     * Modifie l'adresse email de l'utilisateur.
     * 
     * @param email la nouvelle adresse email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retourne le mot de passe de l'utilisateur.
     * 
     * @return le mot de passe de l'utilisateur
     */
    public String getMotDePasse() {
        return motDePasse;
    }

    /**
     * Modifie le mot de passe de l'utilisateur.
     * 
     * @param motDePasse le nouveau mot de passe
     */
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }
}