package com.example.smartexpensemanager.models;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;


/**
 * Expense — Modèle Realm représentant une dépense.
 *
 * Champs :
 *   - id          : identifiant unique (UUID)
 *   - amount      : montant en €
 *   - category    : catégorie (Alimentation, Transport, Loisirs…)
 *   - description : texte libre
 *   - date        : date au format "yyyy-MM-dd"
 *   - timestamp   : milliseconde de création (pour le tri)
 */
public class Expense extends RealmObject {

    @PrimaryKey
    private String id;

    private double amount;

    @Required
    private String category;

    private String description;

    @Required
    private String date; // format yyyy-MM-dd

    private long timestamp;

    // ---- Constructeurs ----

    public Expense() {
        // Constructeur vide requis par Realm
    }

    // ---- Getters / Setters ----

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
