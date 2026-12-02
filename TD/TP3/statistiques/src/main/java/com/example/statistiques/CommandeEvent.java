package com.example.statistiques;

public class CommandeEvent {
    private Long commandeId;
    private Long clientId;
    private String produit;
    private double montant;
    private String date;

    public CommandeEvent() {}

    public Long getCommandeId() { return commandeId; }
    public void setCommandeId(Long commandeId) { this.commandeId = commandeId; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public String getProduit() { return produit; }
    public void setProduit(String produit) { this.produit = produit; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}