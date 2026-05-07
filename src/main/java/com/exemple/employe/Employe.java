package com.exemple.employe;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "employes")
public class Employe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String departement;
    private double salaire;

    // Constructeur par défaut (obligatoire pour JPA)
    public Employe() {}

    // Constructeur avec paramètres
    public Employe(String nom, String departement, double salaire) {
        this.nom = nom;
        this.departement = departement;
        this.salaire = salaire;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public double getSalaire() {
        return salaire;
    }

    public void setSalaire(double salaire) {
        this.salaire = salaire;
    }

    // Pour faciliter les assertions
    @Override
    public String toString() {
        return "Employe{id=" + id + ", nom='" + nom + "', departement='" + departement + "', salaire=" + salaire + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employe employe = (Employe) o;
        return Double.compare(salaire, employe.salaire) == 0 &&
                Objects.equals(id, employe.id) &&
                Objects.equals(nom, employe.nom) &&
                Objects.equals(departement, employe.departement);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, departement, salaire);
    }
}