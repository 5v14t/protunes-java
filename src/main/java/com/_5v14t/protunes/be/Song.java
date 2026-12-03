package com._5v14t.protunes.be;

import javafx.scene.media.Media;
import javafx.util.Duration;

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
    private Duration duration = Duration.UNKNOWN;



    // Constructor
    // Constructor: loading from the DATABASE
    public Song(int id, String title, String artist, String genre, File file, int durationSeconds) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.file = file;
        this.duration = Duration.seconds(durationSeconds);
    }

    // Constructor: NEW songs made in the program
    public Song(String title, String artist, String genre, File file) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.file = file;
        this.media = new Media(file.toURI().toString());
        // duration stays UNKNOWN until the media is ready (see below)
    }


    // Getters
    public String getTitle() {return title;}
    public String getArtist() {return artist;}
    public String getGenre() {return genre;}

    public void getFile(Path path) {
        this.file = new File(path.toFile().getAbsolutePath());
        this.file = new File(path.toFile().getPath());
        this.media = null;
    }
    public File getFile() {return file;}

    public BufferedImage getArtwork() {return artwork;}
    public Duration getDuration() { return duration; }
    public int getId(){return id;}

    public Media getMedia() {// Songs loaded from the database have no Media yet, so create it when first needed
        if (media == null && file != null) {
            media = new Media(file.toURI().toString());
        }
        return media;}

    // Used when saving to the database
    public int getDurationSeconds() {
        return duration == null || duration.isUnknown() ? 0 : (int) duration.toSeconds();
    }

    // Setters
    public void setTitle(String title) {this.title = title;}
    public void setArtist(String artist) {this.artist = artist;}
    public void setGenre(String genre) {this.genre = genre;}
    public void setFile(Path path) {this.file = new File(path.toString());}
    public void setArtwork(BufferedImage artwork) {this.artwork = artwork;}
    public void setDuration(Duration duration) { this.duration = duration; }

    // Other
    @Override
    public String toString() {
        return title + " - " + artist;
    }

    public String getFormattedDuration() {
        int total = getDurationSeconds();
        return String.format("%d:%02d", total / 60, total % 60);
    }
}
