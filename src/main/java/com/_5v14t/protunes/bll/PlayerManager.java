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

/**
 * Coordinates the song that is playing and the songs waiting to play next.
 *
 * <p>This class keeps the player information that several parts of the
 * interface need to share, such as the current title, artist, artwork,
 * progress, volume, queue, and playback history.</p>
 */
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

    /**
     * Makes a song the active song and begins playing it.
     *
     * <p>The method also refreshes the information shown in the player, such
     * as the title, artist, artwork, duration, progress, and volume.</p>
     *
     * @param song the song that should replace the currently playing song
     */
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

    /**
     * Pauses the active song when it is playing, or resumes it when it is paused.
     *
     * <p>If no song has been selected yet, the method leaves the player
     * unchanged.</p>
     */
    static public void togglePlayback() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
        }
    }

    /**
     * Selects a song as the active song and starts playing it.
     *
     * @param song the song to play; a {@code null} value is ignored
     */
    static public void setSong (Song song) {
        if (song == null) return;
        loadSong(song);
    }

    /**
     * Returns the changing title of the active song.
     *
     * @return a property containing the title shown by the player
     */
    static public StringProperty titleProperty() {
        return title;
    }

    /**
     * Returns the changing artist name of the active song.
     *
     * @return a property containing the artist shown by the player
     */
    static public StringProperty artistProperty() {
        return artist;
    }

    /**
     * Returns the current position within the active song.
     *
     * @return a property containing the current playback position
     */
    static public ObjectProperty<Duration> progressProperty() {
        return progress;
    }

    /**
     * Returns the total length of the active song when it is known.
     *
     * @return a property containing the active song's total duration
     */
    static public ObjectProperty<Duration> totalDurationProperty() {
        return totalDuration;
    }

    /**
     * Returns the artwork associated with the active song.
     *
     * @return a property containing the active song's artwork
     */
    static public ObjectProperty<BufferedImage> artworkProperty() {
        return artwork;
    }

    /**
     * Moves playback to a chosen position in the active song.
     *
     * <p>If there is no active song, the request is ignored.</p>
     *
     * @param seekTime the position to move to
     */
    static public void seek(Duration seekTime) {
        if (mediaPlayer == null) return;
        mediaPlayer.seek(seekTime);
    }

    /**
     * Returns the current state of playback.
     *
     * @return a read-only property describing whether the player is playing,
     * paused, stopped, or in another playback state
     */
    static public ReadOnlyObjectProperty<MediaPlayer.Status> statusProperty() {
        return status;
    }

    /**
     * Adds a song to the end of the waiting queue.
     *
     * <p>When nothing is currently playing, the newly added song is started
     * immediately.</p>
     *
     * @param song the song to play after the songs already waiting
     */
    static public void addToQueue(Song song) {
        queue.add(song);

        if (mediaPlayer == null || mediaPlayer.getStatus() == Status.STOPPED) playNextSong();
    }

    /**
     * Places a song first in the waiting queue.
     *
     * <p>The current song continues playing; the supplied song becomes the
     * next song to play.</p>
     *
     * @param song the song that should play next
     */
    static public void queueNext(Song song) {
        queue.addFirst(song);
    }

    /**
     * Removes every song waiting after the current song.
     */
    static public void clearQueue() {
        queue = new ArrayList<>();
    }

    /**
     * Handles the end of the active song by continuing with the queue when possible.
     */
    static private void onEndOfMedia() {
        if (queue.isEmpty()) mediaPlayer.stop();
        else playNextSong();
    }

    /**
     * Returns to the most recently played song.
     *
     * <p>The current song is placed at the front of the queue so it can be
     * played again afterward. Nothing happens when there is no listening
     * history.</p>
     */
    static public void playPrevious() {
        if (history.isEmpty()) return;

        queue.addFirst(currentSong.get());
        loadSong(history.removeLast());
    }

    /**
     * Plays the first song waiting in the queue.
     *
     * <p>When the queue is empty, playback stops instead of changing the
     * current song.</p>
     */
    static public void playNextSong() {
        if (queue.isEmpty()) {
            mediaPlayer.stop();
            return;
        }   // nothing to skip to

        if (currentSong.get() != null) history.add(currentSong.get());
        loadSong(queue.removeFirst());
    }

    /**
     * Starts the current song again from its beginning.
     */
    static public void startFromBeginning() {
        loadSong(currentSong.get());
    }

    /**
     * Returns the volume setting shared by the player controls.
     *
     * @return a property whose value ranges from silent to full volume
     */
    static public DoubleProperty volumeProperty() { return volume; }

    /**
     * Returns the song that is currently selected for playback.
     *
     * @return the active song, or {@code null} when no song has been selected
     */
    static public Song getCurrentSong() {
        return currentSong.get();
    }

    /**
     * Creates the playable media source for a song's local file.
     *
     * @param song the song whose audio file should be used
     * @return a media source for the supplied song
     */
    static public Media getMediaOf(Song song) {
        return new Media(song.getFile().toURI().toString());
    }
}
