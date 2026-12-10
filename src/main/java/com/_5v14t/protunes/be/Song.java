package com._5v14t.protunes.be;

import javafx.util.Duration;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * Represents the information ProTunes keeps about one song.
 *
 * <p>The object stores the song's editable details, its local file, optional
 * artwork, saved identifier, and known duration. It does not decide how a song
 * is played or saved; other layers use this object as the shared song record.</p>
 */
public class Song {
    private String title;
    private String artist;
    private String genre;
    private File file;
    private BufferedImage artwork;
    private Integer id;
    private Duration duration = Duration.UNKNOWN;

    /**
     * Creates a song with the details chosen by the user.
     *
     * @param title the song title to show in ProTunes
     * @param artist the artist or performer to show for the song
     * @param genre the genre assigned to the song
     * @param file the local audio file for the song
     */
    public Song(String title, String artist, String genre, File file) {
        setTitle(title);
        setArtist(artist);
        setGenre(genre);
        setFile(file);
    }

    /**
     * Returns the song title currently stored for this song.
     *
     * @return the song title
     */
    public String getTitle() { return title; }

    /**
     * Returns the artist currently stored for this song.
     *
     * @return the artist or performer name
     */
    public String getArtist() { return artist; }

    /**
     * Returns the genre currently stored for this song.
     *
     * @return the song genre
     */
    public String getGenre() { return genre; }

    /**
     * Returns the local file that supplies this song's audio.
     *
     * @return the audio file, or {@code null} when no file has been assigned
     */
    public File getFile() { return file; }

    /**
     * Returns the cover artwork associated with this song.
     *
     * @return the artwork image, or {@code null} when no artwork is available
     */
    public BufferedImage getArtwork() { return artwork; }

    /**
     * Returns the known playing length of the song.
     *
     * @return the song duration, or {@code null} when the length is not known yet
     */
    public Duration getDuration() { return duration == null || duration.isUnknown() ? null : this.duration; }

    /**
     * Returns the identifier used to recognize this song after it has been saved.
     *
     * @return the song's saved identifier
     */
    public int getId() { return id; }

    /**
     * Replaces the song title.
     *
     * @param title the new title to store
     */
    public void setTitle(String title) { this.title = title; }

    /**
     * Replaces the artist or performer name.
     *
     * @param artist the new artist name to store
     */
    public void setArtist(String artist) { this.artist = artist; }

    /**
     * Replaces the song genre.
     *
     * @param genre the new genre to store
     */
    public void setGenre(String genre) { this.genre = genre; }

    /**
     * Replaces the local audio file associated with this song.
     *
     * @param file the new audio file to store
     */
    public void setFile(File file) { this.file = file; }

    /**
     * Stores the playing length that has been found for the song.
     *
     * @param duration the known duration, or an unknown duration when it is unavailable
     */
    public void setDuration(Duration duration) { this.duration = duration; }

    /**
     * Stores cover artwork for use in the song lists and player.
     *
     * @param image the artwork image, or {@code null} when no artwork was found
     */
    public void setArtwork(BufferedImage image) { this.artwork = image; }

    /**
     * Assigns the saved identifier the first time one becomes available.
     *
     * <p>An existing identifier is kept so a song continues to refer to the
     * same saved record.</p>
     *
     * @param id the identifier to assign to this song
     */
    public void setID(int id) { if (this.id == null) this.id = id; }
}
