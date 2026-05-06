package com.exemple.facturation;

public class Facture {
    private Client client;
    private double montant;
    private Long id;
    private static Long compteur = 0L;

    public Facture(Client client, double montant) {
        this.client = client;
        this.montant = montant;
        this.id = ++compteur;
    }

    public Client getClient() { return client; }
    public double getMontant() { return montant; }
    public Long getId() { return id; }
}