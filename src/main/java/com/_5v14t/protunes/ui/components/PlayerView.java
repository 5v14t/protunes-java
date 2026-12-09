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

public class PlayerView extends HBox {
    @FXML private Button      btnPlayPause;
    @FXML private ImageView   imgCover;
    @FXML private Label       lblSongTitle;
    @FXML private Label       lblSongArtist;
    @FXML private Slider      sldProgressBar;
    @FXML private Slider      sldVolume;
    private PlayerManager     playerManager;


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
                        updateSliderValue(sldProgressBar, percent);
                    }
                }
        );

        handleVolume();
    }

    public void backwardBtnClicked() {
        if (sldProgressBar.getValue() < 6000) playerManager.playPrevious();
        else playerManager.startFromBeginning();
    }

    public void playBtnClicked() {
        playerManager.togglePlayback();
    }

    public void forwardBtnClicked() {
        playerManager.playNextSong();
    }

    // TODO
    public void showMore() {
        // show options to add the song to a playlist
    }


    public void handleVolume() {
        sldVolume.setMin(0);
        sldVolume.setMax(1);
        sldVolume.setValue(1.0);
        sldVolume.valueProperty().bindBidirectional(playerManager.volumeProperty());
        sldVolume.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    double percent = sldVolume.getValue() / sldVolume.getMax() * 100;
                    updateSliderValue(sldVolume, percent);
                }
        );
    }

    public void onReleaseThumb() { playerManager.seek(Duration.millis(sldProgressBar.getValue())); }

    public void updateSliderValue(Slider slider, Double value) {
        String stop = "to right, white " + value + "%, rgba(0,0,0,0.3) " + value + "%";
        slider.lookup(".track").setStyle("-fx-background-color: linear-gradient(" + stop + ")");
    }
}
