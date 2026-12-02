package com._5v14t.protunes.be;

import javafx.scene.media.Media;
import javafx.util.Duration;

import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;

public class Song {
    private String title;
    private String artist;
    private String genre;
    private File file;
    private BufferedImage artwork;
    private int id;
    private Media media;



    // Constructor
    public Song(int id, String title, String artist, String genre, File file) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.file = file;


    }

    public Song(String title, String artist, String genre, File file) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.file = file;
        this.media = new Media(file.toURI().toString());
    }


    // Getters
    public String getTitle() {return title;}
    public String getArtist() {return artist;}
    public String getGenre() {return genre;}
    public File getFile() {return file;}
    public BufferedImage getArtwork() {return artwork;}
    public Media getMedia() {return media;}
    public Duration getDuration()
    {if (media == null) return Duration.UNKNOWN;
        return media.getDuration();
    }
    public int getId() {return id;}


    // Setters
    public void setTitle(String title) {this.title = title;}
    public void setArtist(String artist) {this.artist = artist;}
    public void setGenre(String genre) {this.genre = genre;}
    public void setFile(Path path) {this.file = new File(path.toString());}
    public void setArtwork(BufferedImage artwork) {this.artwork = artwork;}

    // Other

    public String toString(){
        return title + " - " + artist;
    }

    // TODO
    public String getFormattedDuration() {
        return "";
        /*
        double minutes = durationSeconds / 60;
        double seconds = durationSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);*/
    }
}
