package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.SongDAO;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.util.List;

/**
 * Handles song actions requested by the user interface.
 *
 * <p>It prepares a song's artwork and duration before saving it, loads songs
 * for display, and coordinates changes and deletion through the song data
 * access class.</p>
 */
public class SongManager {
    private final SongDAO songDao = new SongDAO();
    private MediaPlayer durationReader;


    /**
     * Creates and saves a new song chosen by the user.
     *
     * <p>The song's artwork and playing length are collected when possible
     * before the song is saved. The supplied action is run after the save
     * finishes, even when the file's length could not be read.</p>
     *
     * @param title the title to save for the song
     * @param artist the artist to save for the song
     * @param genre the genre to save for the song
     * @param file the audio file selected for the song
     * @param onComplete the action to run after the save has completed
     */
    public void createSong(String title, String artist, String genre, File file, Runnable onComplete) {
        Song song = new Song(title, artist, genre, file);
        song.setArtwork(SongMetadataReader.getImage(song));

        Media songMedia = PlayerManager.getMediaOf(song);
        durationReader = new MediaPlayer(songMedia);

        durationReader.setOnReady(() -> {
            song.setDuration(songMedia.getDuration());
            durationReader.dispose();
            songDao.addSong(song);
            onComplete.run();
        });

        durationReader.setOnError(() -> {
            durationReader.dispose();
            songDao.addSong(song);          // couldn't read the file: saved with duration 0
            onComplete.run();
        });
    }

    /**
     * Loads every saved song and attaches available cover artwork.
     *
     * @return all saved songs, ready to be shown in the interface
     */
    public List<Song> getAllSongs(){
        List<Song> songs = songDao.getAllSongs();
        songs.forEach(song -> song.setArtwork(SongMetadataReader.getImage(song)));
        return songs;
    }

    /**
     * Deletes a song and removes it from any playlists that contain it.
     *
     * @param song the song to delete
     */
    public void deleteSong(Song song){songDao.deleteSong(song);}

    /**
     * Updates an existing song with the details currently entered by the user.
     *
     * <p>When a replacement file is supplied, its information is used for the
     * updated song. The supplied action is run after the update is saved.</p>
     *
     * @param song the existing song to update
     * @param title the replacement title
     * @param artist the replacement artist
     * @param genre the replacement genre
     * @param newFile an optional replacement audio file; {@code null} keeps the current file
     * @param onComplete the action to run after the update has completed
     */
    public void updateSong(Song song, String title, String artist, String genre, File newFile, Runnable onComplete) {
        song.setTitle(title);
        song.setArtist(artist);
        song.setGenre(genre);
        song.setArtwork(SongMetadataReader.getImage(song));
        if (newFile != null) {
            song.setFile(newFile);
        }

        Runnable saveSong = () -> {
            songDao.updateSong(song);
            onComplete.run();
        };

        // no readable file: save the text changes and keep the old duration
        if (song.getFile() == null || !song.getFile().exists()) {
            saveSong.run();
            return;
        }
        Media songMedia = PlayerManager.getMediaOf(song);
        durationReader = new MediaPlayer(songMedia);

        durationReader.setOnReady(() -> {
            song.setDuration(songMedia.getDuration());
            durationReader.dispose();
            saveSong.run();
        });

        durationReader.setOnError(() -> {
            durationReader.dispose();
            saveSong.run();
        });
    }
}
