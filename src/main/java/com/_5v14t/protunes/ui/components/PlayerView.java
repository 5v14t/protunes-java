package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.bll.PlayerManager;
import javafx.beans.binding.Bindings;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Displays the controls and information for the currently playing song.
 *
 * <p>The view shows the title, artist, artwork, progress, duration, volume,
 * playback buttons, and actions available from the More button.</p>
 */
public class PlayerView extends HBox implements Initializable {
    @FXML private Button      btnPlayPause;
    @FXML private ImageView   imgCover;
    @FXML private Label       lblSongTitle;
    @FXML private Label       lblSongArtist;
    @FXML private Slider      sldProgressBar;
    @FXML private Slider      sldVolume;
    @FXML private Button      btnMore;

    private ContextMenu songMenu;


    /**
     * Creates the player view and loads its visual layout.
     */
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

    /**
     * Connects the player controls to the shared player information.
     *
     * <p>It keeps the displayed song details, progress, artwork, play button,
     * and volume control up to date while a song is playing.</p>
     *
     * @param location the location of the loaded layout
     * @param resources optional text resources supplied with the layout
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblSongTitle.textProperty().bind(PlayerManager.titleProperty());
        lblSongArtist.textProperty().bind(PlayerManager.artistProperty());
        imgCover.imageProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            BufferedImage artwork = PlayerManager.artworkProperty().get();
                            return artwork == null ? null : SwingFXUtils.toFXImage(artwork, null);
                        },
                        PlayerManager.artworkProperty()
                )
        );
        sldProgressBar.maxProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            Duration duration = PlayerManager.totalDurationProperty().get();
                            return duration == null || duration.isUnknown() ? 0.0 : duration.toMillis();
                        },
                        PlayerManager.totalDurationProperty()
                )
        );
        PlayerManager.progressProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (!sldProgressBar.isPressed()) {
                    sldProgressBar.setValue(newValue.toMillis());
                }
            }
        );
        PlayerManager.statusProperty().addListener(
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

    /**
     * Goes to the previous song when the current song has just started.
     *
     * <p>If the current song has already played for several seconds, it starts
     * that song again instead.</p>
     */
    public void backwardBtnClicked() {
        if (sldProgressBar.getValue() < 6000) PlayerManager.playPrevious();
        else PlayerManager.startFromBeginning();
    }

    /**
     * Pauses or resumes the currently selected song.
     */
    public void playBtnClicked() {
        PlayerManager.togglePlayback();
    }

    /**
     * Skips to the next song waiting in the queue.
     */
    public void forwardBtnClicked() {
        PlayerManager.playNextSong();
    }

    /**
     * Supplies the menu shown when the user opens the More button.
     *
     * @param songMenu the menu containing actions for the current song
     */
    public void setSongMenu(ContextMenu songMenu) {
        this.songMenu = songMenu;
    }

    /**
     * Shows the current-song menu above the More button.
     *
     * @param event the button action that requested the menu
     */
    @FXML
    private void showMore(ActionEvent event) {
        if (songMenu != null) {
            songMenu.show(btnMore, Side.TOP, 0, 0);
        }
    }

    /**
     * Prepares the volume control and keeps it synchronized with the player.
     *
     * <p>It also refreshes the slider's visible fill as the user changes the
     * volume.</p>
     */
    public void handleVolume() {
        sldVolume.setMin(0);
        sldVolume.setMax(1);
        sldVolume.valueProperty().bindBidirectional(PlayerManager.volumeProperty());
        sldVolume.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    double percent = sldVolume.getValue() / sldVolume.getMax() * 100;
                    updateSliderValue(sldVolume, percent);
                }
        );
    }

    /**
     * Moves playback to the position chosen with the progress slider.
     */
    public void onReleaseThumb() { PlayerManager.seek(Duration.millis(sldProgressBar.getValue())); }

    /**
     * Updates a slider's visible fill to match its current percentage.
     *
     * @param slider the slider whose fill should be refreshed
     * @param value the percentage to show as filled
     */
    public void updateSliderValue(Slider slider, Double value) {
        String stop = "to right, white " + value + "%, rgba(0,0,0,0.3) " + value + "%";
        slider.lookup(".track").setStyle("-fx-background-color: linear-gradient(" + stop + ")");
    }
}
