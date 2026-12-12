package com.agencevoyage.model;

import javafx.beans.property.*;
import java.util.Date;

public class Post {
    private IntegerProperty id = new SimpleIntegerProperty();
    private StringProperty auteur = new SimpleStringProperty();
    private StringProperty description = new SimpleStringProperty();
    private StringProperty cheminPhoto = new SimpleStringProperty();
    private IntegerProperty likes = new SimpleIntegerProperty();
    private Date dateCreation;

    public Post() {}

    public Post(int id, String auteur, String description, String cheminPhoto, int likes, Date dateCreation) {
        setId(id);
        setAuteur(auteur);
        setDescription(description);
        setCheminPhoto(cheminPhoto);
        setLikes(likes);
        this.dateCreation = dateCreation;
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public String getAuteur() { return auteur.get(); }
    public StringProperty auteurProperty() { return auteur; }
    public void setAuteur(String auteur) { this.auteur.set(auteur); }

    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }
    public void setDescription(String description) { this.description.set(description); }

    public String getCheminPhoto() { return cheminPhoto.get(); }
    public StringProperty cheminPhotoProperty() { return cheminPhoto; }
    public void setCheminPhoto(String cheminPhoto) { this.cheminPhoto.set(cheminPhoto); }

    public int getLikes() { return likes.get(); }
    public IntegerProperty likesProperty() { return likes; }
    public void setLikes(int likes) { this.likes.set(likes); }

    public Date getDateCreation() { return dateCreation; }

    // === AJOUTÉ UNIQUEMENT POUR QUE getDate() FONCTIONNE ===
    public Date getDate() {
        return dateCreation;
    }
}