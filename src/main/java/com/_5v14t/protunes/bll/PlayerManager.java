package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import javafx.beans.property.*;

import java.awt.image.BufferedImage;
import javafx.util.Duration;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;

public class PlayerManager {
    private MediaPlayer                         player;
    private final ObjectProperty<Song>          currentSong = new SimpleObjectProperty<>();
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
        Media media = new Media(song.getFile().toURI().toString());
        player = new MediaPlayer(media);

        this.title.set(song.getTitle());
        this.artist.set(song.getArtist());
        this.progress.bind(player.currentTimeProperty());
        this.artwork.set(song.getArtwork());
        this.totalDuration.bind(player.totalDurationProperty());
        player.play();
    }

    public void togglePlayback() {
        if (player.getStatus() == MediaPlayer.Status.PLAYING) {
            player.pause();
        } else {
            player.play();
        }
    }

    public void setSong (Song song) {
        if (song == null) return;
        this.currentSong.set(song);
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

    public void seek(Duration seekTime) {
        player.seek(seekTime);
    }

    public ReadOnlyObjectProperty<MediaPlayer.Status> statusProperty() {
        return player.statusProperty();
    }
}
