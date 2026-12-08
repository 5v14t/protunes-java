package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import javafx.beans.property.*;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javafx.util.Duration;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer.Status;

public class PlayerManager {
    private MediaPlayer                         mediaPlayer;
    private final ObjectProperty<Song>          currentSong = new SimpleObjectProperty<>();
    private final StringProperty                title = new SimpleStringProperty();
    private final StringProperty                artist = new SimpleStringProperty();
    private final ObjectProperty<Duration>      progress = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<BufferedImage> artwork = new SimpleObjectProperty<>();
    private final ObjectProperty<Duration>      totalDuration = new SimpleObjectProperty<>();
    private final ObjectProperty<Status>        status = new SimpleObjectProperty<>();
    private final DoubleProperty                volume = new SimpleDoubleProperty(0.5);

    private List<Song>                          queue = new ArrayList<>();
    private List<Song>                          history = new ArrayList<>();


    public PlayerManager() {
        this.currentSong.addListener(
                ((observable, oldValue, newValue) -> loadSong(newValue))
        );
    }

    private void loadSong(Song song) {
        Media media = new Media(song.getFile().toURI().toString());
        if (mediaPlayer != null) mediaPlayer.stop();
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setOnEndOfMedia(this::onEndOfMedia);
        status.bind(mediaPlayer.statusProperty());

        mediaPlayer.volumeProperty().bind(volume);
        this.title.set(song.getTitle());
        this.artist.set(song.getArtist());
        this.progress.bind(mediaPlayer.currentTimeProperty());
        this.artwork.set(song.getArtwork());
        this.totalDuration.bind(mediaPlayer.totalDurationProperty());
        mediaPlayer.play();
    }

    public void togglePlayback() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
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
        if (mediaPlayer == null) return;
        mediaPlayer.seek(seekTime);
    }

    public ReadOnlyObjectProperty<MediaPlayer.Status> statusProperty() {
        return this.status;
    }

    public void addToQueue(Song song) {
        queue.add(song);

        if (mediaPlayer == null || mediaPlayer.getStatus() == Status.STOPPED) playNextSong();
    }

    public void queueNext(Song song) {
        queue.addFirst(song);
    }

    public void clearQueue() {
        queue = new ArrayList<>();
    }

    private void onEndOfMedia() {
        if (queue.isEmpty()) mediaPlayer.stop();
        else playNextSong();
    }

    public void playPrevious() {
        if (history.isEmpty()) return;

        queue.addFirst(currentSong.get());
        setSong(history.removeLast());
    }

    public void playNextSong() {
        if (queue.isEmpty()) return;   // nothing to skip to

        if (currentSong.get() != null) history.add(currentSong.get());
        setSong(queue.removeFirst());
    }

    public void startFromBeginning() {
        loadSong(currentSong.get());
    }

    public DoubleProperty volumeProperty() { return volume; }
}
