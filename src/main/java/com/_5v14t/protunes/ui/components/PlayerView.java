package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.bll.PlayerManager;
import javafx.beans.binding.Bindings;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.io.IOException;

import static java.awt.Color.white;

public class PlayerView extends HBox {
    @FXML private Button      btnBackward;
    @FXML private Button      btnPlayPause;
    @FXML private Button      btnForward;
    @FXML private ImageView   imgCover;
    @FXML private Label       lblSongTitle;
    @FXML private Label       lblSongArtist;
    @FXML private Slider      sldProgressBar;
    @FXML private Button      btnMore;
    private PlayerManager     playerManager;
    private boolean           resumeAfterSeek;

    public PlayerView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("PlayerView.fxml"));

        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setPlayerManager(PlayerManager player) {
        this.playerManager = player;
        initializeBinding();
    }

    private void initializeBinding() {
        lblSongTitle.textProperty().bind(playerManager.titleProperty());
        lblSongArtist.textProperty().bind(playerManager.artistProperty());
        imgCover.imageProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            BufferedImage artwork = playerManager.artworkProperty().get();
                            return artwork == null ? null : SwingFXUtils.toFXImage(artwork, null);
                        },
                        playerManager.artworkProperty()
                )
        );
        sldProgressBar.maxProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            Duration duration = playerManager.totalDurationProperty().get();
                            return duration == null || duration.isUnknown() ? 0.0 : duration.toMillis();
                        },
                        playerManager.totalDurationProperty()
                )
        );
        playerManager.progressProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (!sldProgressBar.isPressed()) {
                    sldProgressBar.setValue(newValue.toMillis());
                }
            }
        );
        playerManager.statusProperty().addListener(
                (observable, oldStatus, newStatus) -> {
                    if (newStatus == MediaPlayer.Status.PLAYING) btnPlayPause.setText("\uDBC0\uDE86");
                    else btnPlayPause.setText("\uDBC0\uDE84");
                }
        );
        sldProgressBar.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (sldProgressBar.getMax() > 0) {
                        double percent = sldProgressBar.getValue() / sldProgressBar.getMax() * 100;
                        updateSliderValue(percent);
                    }
                }
        );
    }

    // TODO
    public void backwardBtnClicked() {
        // Access the Player Manager
        // Check if the song is less than 6 sec in
            // play precious song
        // else
            // start the song from the beginning
    }

    // TODO
    public void playBtnClicked() {
        playerManager.togglePlayback();
    }

    // TODO
    public void forwardBtnClicked() {
        // Access the playerManager Manager
        // play the next song
    }

    // TODO
    public void showMore() {
        // show options to add the song to a playlist
    }

    public void onPress() {
        MediaPlayer.Status status = playerManager.statusProperty().get();
        if (status == null) return; // no song loaded

        resumeAfterSeek = status == MediaPlayer.Status.PLAYING;
    }

    public void onReleaseThumb() {
        if (playerManager.statusProperty().get() == null) return;

        playerManager.seek(Duration.millis(sldProgressBar.getValue()));
        if (resumeAfterSeek) playerManager.play();
    }

    public void updateSliderValue(Double value) {
        String stop = "to right, white " + value + "%, rgba(0,0,0,0.3) " + value + "%";
        sldProgressBar.lookup(".track").setStyle("-fx-background-color: linear-gradient(" + stop + ")");
    }
}
