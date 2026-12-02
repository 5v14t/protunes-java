package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.bll.PlayerManager;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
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
    @FXML private Button      btnBackward;
    @FXML private Button      btnPlayPause;
    @FXML private Button      btnForward;
    @FXML private ImageView   imgCover;
    @FXML private Label       lblSongTitle;
    @FXML private Label       lblSongArtist;
    @FXML private Slider      sldProgressBar;
    @FXML private Button      btnMore;
    private PlayerManager     player;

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
        this.player = player;
        initializeBinding();
    }

    private void initializeBinding() {
        lblSongTitle.textProperty().bind(player.titleProperty());
        lblSongArtist.textProperty().bind(player.artistProperty());
        imgCover.imageProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            BufferedImage artwork = player.artworkProperty().get();
                            return artwork == null ? null : SwingFXUtils.toFXImage(artwork, null);
                        },
                        player.artworkProperty()
                )
        );
        sldProgressBar.maxProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            ObjectProperty<Duration> duration = player.totalDurationProperty().get();
                            return duration == null ? 0.0 : duration.get();
                        },
                        player.totalDurationProperty()
                )
        );
        player.progressProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (!sldProgressBar.isValueChanging()) sldProgressBar.setValue(newValue.toMillis());
            }

        );
        sldProgressBar.valueChangingProperty().addListener(
            (observable, wasChanging, isChanging) ->  {
                if (!isChanging) player.seek(Duration.millis(sldProgressBar.getValue()));
            }
        );
        player.statusProperty().addListener(
                (observable, oldStatus, newStatus) -> {
                    if (newStatus == MediaPlayer.Status.PLAYING) btnPlayPause.setText("\uDBC0\uDE86");
                    else btnPlayPause.setText("\uDBC0\uDE84");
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
        player.togglePlayback();
    }

    // TODO
    public void forwardBtnClicked() {
        // Access the player Manager
        // play the next song
    }

    // TODO
    public void showMore() {
        // show options to add the song to a playlist
    }
}
