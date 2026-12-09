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
    static private MediaPlayer                         mediaPlayer;
    static private final ObjectProperty<Song>          currentSong = new SimpleObjectProperty<>();
    static private final StringProperty                title = new SimpleStringProperty();
    static private final StringProperty                artist = new SimpleStringProperty();
    static private final ObjectProperty<Duration>      progress = new SimpleObjectProperty<>(Duration.ZERO);
    static private final ObjectProperty<BufferedImage> artwork = new SimpleObjectProperty<>();
    static private final ObjectProperty<Duration>      totalDuration = new SimpleObjectProperty<>();
    static private final ObjectProperty<Status>        status = new SimpleObjectProperty<>();
    static private final DoubleProperty                volume = new SimpleDoubleProperty(1.0);

    static private List<Song>                          queue = new ArrayList<>();
    static private List<Song>                          history = new ArrayList<>();

    private static void loadSong(Song song) {
        currentSong.set(song);
        Media media = new Media(song.getFile().toURI().toString());
        if (mediaPlayer != null) mediaPlayer.stop();
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setOnEndOfMedia(PlayerManager::onEndOfMedia);
        status.bind(mediaPlayer.statusProperty());

        mediaPlayer.volumeProperty().bind(volume);
        title.set(song.getTitle());
        artist.set(song.getArtist());
        progress.bind(mediaPlayer.currentTimeProperty());
        artwork.set(song.getArtwork());
        totalDuration.bind(mediaPlayer.totalDurationProperty());
        mediaPlayer.play();
    }

    static public void togglePlayback() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
        }
    }

    static public void setSong (Song song) {
        if (song == null) return;
        loadSong(song);
    }

    static public StringProperty titleProperty() {
        return title;
    }

    static public StringProperty artistProperty() {
        return artist;
    }

    static public ObjectProperty<Duration> progressProperty() {
        return progress;
    }

    static public ObjectProperty<Duration> totalDurationProperty() {
        return totalDuration;
    }

    static public ObjectProperty<BufferedImage> artworkProperty() {
        return artwork;
    }

    static public void seek(Duration seekTime) {
        if (mediaPlayer == null) return;
        mediaPlayer.seek(seekTime);
    }

    static public ReadOnlyObjectProperty<MediaPlayer.Status> statusProperty() {
        return status;
    }

    static public void addToQueue(Song song) {
        queue.add(song);

        if (mediaPlayer == null || mediaPlayer.getStatus() == Status.STOPPED) playNextSong();
    }

    static public void queueNext(Song song) {
        queue.addFirst(song);
    }

    static public void clearQueue() {
        queue = new ArrayList<>();
    }

    static private void onEndOfMedia() {
        if (queue.isEmpty()) mediaPlayer.stop();
        else playNextSong();
    }

    static public void playPrevious() {
        if (history.isEmpty()) return;

        queue.addFirst(currentSong.get());
        loadSong(history.removeLast());
    }

    static public void playNextSong() {
        if (queue.isEmpty()) {
            mediaPlayer.stop();
            return;
        }   // nothing to skip to

        if (currentSong.get() != null) history.add(currentSong.get());
        loadSong(queue.removeFirst());
    }

    static public void startFromBeginning() {
        loadSong(currentSong.get());
    }

    static public DoubleProperty volumeProperty() { return volume; }

    static public Song getCurrentSong() {
        return currentSong.get();
    }

    static public Media getMediaOf(Song song) {
        return new Media(song.getFile().toURI().toString());
    }
}
