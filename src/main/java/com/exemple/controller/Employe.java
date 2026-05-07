package com.exemple.controller;

public class Employe {
    private Long id;
    private String nom;
    private String departement;
    private double salaire;

    public Employe() {}

    public Employe(Long id, String nom, String departement, double salaire) {
        this.id = id;
        this.nom = nom;
        this.departement = departement;
        this.salaire = salaire;
    }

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
}