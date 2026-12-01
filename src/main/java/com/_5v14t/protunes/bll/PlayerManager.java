package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import javafx.beans.property.*;

import java.awt.image.BufferedImage;
import javafx.util.Duration;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;

public class PlayerManager {
    private MediaPlayer                         player;
    private ObjectProperty<Song>                currentSong = new SimpleObjectProperty<>();
    private final StringProperty                title = new SimpleStringProperty();
    private final StringProperty                artist = new SimpleStringProperty();
    private final ObjectProperty<Duration>      progress = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<BufferedImage> artwork = new SimpleObjectProperty<>();
    private final ObjectProperty<Duration>      totalDuration = new SimpleObjectProperty<>();

    public PlayerManager() {
        this.currentSong.addListener(
                ((observable, oldValue, newValue) -> loadSong(newValue))
        );
    }

    public void loadSong(Song song) {
        Media media = new Media(song.getFile().getAbsolutePath());
        player = new MediaPlayer(media);

        this.title.set(song.getTitle());
        this.artist.set(song.getArtist());
        this.progress.bind(player.currentTimeProperty());
        this.artwork.set(song.getArtwork());
        this.totalDuration.set(player.getMedia().getDuration());

        play();
    }

    public void play() {
        player.play();
    }

    public void pause() {
        player.pause();
    }

    public void setSong (ObjectProperty<Song> song) {
        if (song == null) return;
        this.currentSong = song;
    }

    public StringProperty titleProperty() {
        return title;
    }

    public StringProperty artistProperty() {
        return artist;
    }

    public ObjectProperty<Duration> progressProperty() {
        return progress;
    }

    public ObjectProperty<Duration> totalDurationProperty() {
        return totalDuration;
    }

    public ObjectProperty<BufferedImage> artworkProperty() {
        return artwork;
    }

    public MediaPlayer getPlayer() {
        return player;
    }
}
