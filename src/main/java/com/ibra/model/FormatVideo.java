package com.ibra.model;

public class FormatVideo {

    private String id;
    private String nom;


    public FormatVideo(String id, String nom) {
        this.id = id;
        this.nom = nom;
    }


    public String getId() {
        return id;
    }


    public String getNom() {
        return nom;
    }


    @Override
    public String toString() {
        return nom;
    }
}