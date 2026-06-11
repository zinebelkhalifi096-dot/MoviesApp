package com.example.moviesapp_elkhalifi_mvp0;

// Modèle de données : représente un film
public class MyMovieData {

    // Attributs d'un film
    private int    movieId;    // Identifiant unique
    private String movieName;  // Titre du film
    private String movieDate;  // Date de sortie
    private String movieImage; // Chemin de l'affiche

    // Constructeur : crée un film avec ses informations
    public MyMovieData(int movieId, String movieName, String movieDate, String movieImage) {
        this.movieId    = movieId;
        this.movieName  = movieName;
        this.movieDate  = movieDate;
        this.movieImage = movieImage;
    }

    // Getters : retournent les données du film
    public int    getMovieId()    { return movieId; }
    public String getMovieName()  { return movieName; }
    public String getMovieDate()  { return movieDate; }
    public String getMovieImage() { return movieImage; }
}