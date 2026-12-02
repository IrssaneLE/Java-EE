package com.example.commandes;

public class CommandeEvent {
    private int commandeId;
    private int clientId;
    private String produit;
    private double montant;
    private String date;

    public CommandeEvent() {}

    public CommandeEvent(int commandeId, int clientId, String produit,
                         double montant, String date) {
        this.commandeId = commandeId;
        this.clientId = clientId;
        this.produit = produit;
        this.montant = montant;
        this.date = date;
    }

    public int getCommandeId() { return commandeId; }
    public void setCommandeId(int commandeId) { this.commandeId = commandeId; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public String getProduit() { return produit; }
    public void setProduit(String produit) { this.produit = produit; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}