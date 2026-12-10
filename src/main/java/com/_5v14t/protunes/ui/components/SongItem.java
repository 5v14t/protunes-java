package com._5v14t.protunes.ui.components;

import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * Displays a song's artwork, title, and artist inside a list cell.
 */
public class SongItem extends HBox {
    @FXML private ImageView coverImageView;
    @FXML private Label titleLabel;
    @FXML private Label artistLabel;

    /**
     * Creates the song item and loads its visual layout.
     */
    public SongItem() {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("SongItem.fxml")
        );

        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the title currently shown by this item.
     *
     * @return the displayed song title
     */
    public String getTitle() {
        return titleLabel.getText();
    }

    /**
     * Sets the title shown by this item.
     *
     * @param title the song title to display
     */
    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    /**
     * Sets the artist shown below the title.
     *
     * @param artist the artist or performer name to display
     */
    public void setArtist(String artist) {
        artistLabel.setText(artist);
    }

    /**
     * Sets the cover artwork shown beside the song details.
     *
     * @param cover the artwork to display, or {@code null} to show no cover
     */
    public void setCover(BufferedImage cover) {
        coverImageView.setImage(cover == null ? null : SwingFXUtils.toFXImage(cover, null));
    }
}
