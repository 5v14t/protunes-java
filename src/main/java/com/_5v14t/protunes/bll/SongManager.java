package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.SongDAO;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.util.List;

public class SongManager {
    private final SongDAO songDao = new SongDAO();
    private MediaPlayer durationReader;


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

    public List<Song> getAllSongs(){
        List<Song> songs = songDao.getAllSongs();
        songs.forEach(song -> song.setArtwork(SongMetadataReader.getImage(song)));
        return songs;
    }

    public void deleteSong(Song song){songDao.deleteSong(song);}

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
