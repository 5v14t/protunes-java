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

public class SongItem extends HBox {
    @FXML private ImageView coverImageView;
    @FXML private Label titleLabel;
    @FXML private Label artistLabel;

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

    public String getTitle() {
        return titleLabel.getText();
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setArtist(String artist) {
        artistLabel.setText(artist);
    }

    public void setCover(BufferedImage cover) {
        coverImageView.setImage(cover == null ? null : SwingFXUtils.toFXImage(cover, null));
    }
}
