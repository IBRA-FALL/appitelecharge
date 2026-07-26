package com.ibra.model;

import java.util.List;


public class VideoInfo {


    private String titre;

    private String auteur;

    private String duree;

    private String miniature;

    private List<FormatVideo> formats;


    public VideoInfo(String titre,
                     String auteur,
                     String duree,
                     String miniature,
                     List<FormatVideo> formats) {

        this.titre = titre;
        this.auteur = auteur;
        this.duree = duree;
        this.miniature = miniature;
        this.formats = formats;
    }



    public String getTitre() {
        return titre;
    }


    public String getAuteur() {
        return auteur;
    }


    public String getDuree() {
        return duree;
    }


    public String getMiniature() {
        return miniature;
    }


    public List<FormatVideo> getFormats() {
        return formats;
    }

}