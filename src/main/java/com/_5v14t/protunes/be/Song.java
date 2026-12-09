package com._5v14t.protunes.be;

import javafx.util.Duration;
import java.awt.image.BufferedImage;
import java.io.*;

public class Song {
    private String title;
    private String artist;
    private String genre;
    private File file;
    private BufferedImage artwork;
    private Integer id;
    private Duration duration = Duration.UNKNOWN;

    public Song(String title, String artist, String genre, File file) {
        setTitle(title);
        setArtist(artist);
        setGenre(genre);
        setFile(file);
    }

    // Getters
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getGenre() { return genre; }
    public File getFile() { return file; }
    public BufferedImage getArtwork() { return artwork; }
    public Duration getDuration() { return duration == null || duration.isUnknown() ? null : this.duration; }
    public int getId() { return id; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setArtist(String artist) { this.artist = artist; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setFile(File file) { this.file = file; }
    public void setDuration(Duration duration) { this.duration = duration; }
    public void setArtwork(BufferedImage image) { this.artwork = image; }
    public void setID(int id) { if (this.id == null) this.id = id; }
}
