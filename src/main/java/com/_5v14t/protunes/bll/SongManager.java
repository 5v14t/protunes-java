package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.SongDAO;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.util.List;

public class SongManager {
    SongDAO sd = new SongDAO();
    private MediaPlayer durationReader;


    public void createNewSong(String title, String artist, String genre, File file, Runnable onDone) {
        Song song = new Song(title, artist, genre, file);
        song.setArtwork(SongMetadataReader.getImage(song));

        Media songMedia = PlayerManager.getMediaOf(song);
        durationReader = new MediaPlayer(songMedia);

        durationReader.setOnReady(() -> {
            song.setDuration(songMedia.getDuration());
            durationReader.dispose();
            sd.addSong(song);
            onDone.run();
        });

        durationReader.setOnError(() -> {
            durationReader.dispose();
            sd.addSong(song);          // couldn't read the file: saved with duration 0
            onDone.run();
        });
    }

    public List<Song> getAllSongs(){
       List<Song> songs = sd.getAllSongs();
       songs.forEach(song -> song.setArtwork(SongMetadataReader.getImage(song)));
       return songs;
    }

    public void addSongtoPlaylist(Playlist playlist, Song song){
        sd.newLink(playlist, song);
    }

    public void removeSongfromPlaylist(Playlist playlist, Song song){sd.removeLink(playlist, song);}

    public void deleteSong(Song song){sd.deleteSong(song);}

    public void editSong(Song song, String title, String artist, String genre, File newFile, Runnable onDone) {
        song.setTitle(title);
        song.setArtist(artist);
        song.setGenre(genre);
        song.setArtwork(SongMetadataReader.getImage(song));
        if (newFile != null) {
            song.setFile(newFile);
        }

        Runnable save = () -> {
            sd.updateDatabaseSong(song);
            onDone.run();
        };

        // no readable file: save the text changes and keep the old duration
        if (song.getFile() == null || !song.getFile().exists()) {
            save.run();
            return;
        }

        Media songMedia = PlayerManager.getMediaOf(song);
        durationReader = new MediaPlayer(songMedia);

        durationReader.setOnReady(() -> {
            song.setDuration(songMedia.getDuration());
            durationReader.dispose();
            save.run();
        });

        durationReader.setOnError(() -> {
            durationReader.dispose();
            save.run();
        });
    }
}
