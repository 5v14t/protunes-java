package com._5v14t.protunes.be;

/**
 * Represents one saved playlist in ProTunes.
 *
 * <p>A playlist keeps the name shown to the user and the identifier needed to
 * find the same playlist again when it is saved or updated.</p>
 */
public class Playlist {
    private String playlistName;
    private int id;

    /**
     * Creates a playlist from its saved name and identifier.
     *
     * @param name the name that should be shown for the playlist
     * @param id the identifier assigned to the playlist
     */
    public Playlist(String name, int id) {
        this.playlistName = name;
        this.id = id;
    }

    /**
     * Returns the name displayed for this playlist.
     *
     * @return the playlist's current display name
     */
    public String getName() {return playlistName;}

    /**
     * Returns the identifier used to recognize this playlist.
     *
     * @return the playlist's saved identifier
     */
    public int getId() {return id;}

    /**
     * Returns a readable playlist label for controls that display this object.
     *
     * @return the playlist's display name
     */
    @Override
    public String toString() {
        return getName(); // or return name;
    }

}
