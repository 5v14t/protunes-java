package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.PlayerManager;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Creating a Section view class the represents a section in UI.
 * A section view holds in itself a title of the section, a list of items of a specific type T,
 * and a button to add elements to the list.
 * Type T defines what specific type of object the list is going to hold.
 * @param <T> what type the listview will show.
 */
public class SectionView<T> extends StackPane {
    @FXML private Label             lblSectionTitle;
    @FXML private Label             lblItemsInSection;
    @FXML private ListView<T>       lstSection;
    @FXML private Button            btnAdd;
    private PlayerManager           playerManager;

    public SectionView() {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("SectionView.fxml")
        );

        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setTitle(String title) {
        lblSectionTitle.setText(title);
    }

    public String getTitle() {
        return lblSectionTitle.getText();
    }

    public void setItemAmount(int amount) {
        lblItemsInSection.setText(String.valueOf(amount));
    }

    public int getItemAmount() {
        return Integer.parseInt(lblItemsInSection.getText());
    }

    public void setShowButton(boolean visibility) {
        btnAdd.setVisible(visibility);
    }

    public boolean getShowButton() {
        return btnAdd.isVisible();
    }

    public ListView<T> getListView () {
        return lstSection;
    }

    public void setButtonText(String text) {
        btnAdd.setText(text);
    }

    public String getButtonText() {
        return btnAdd.getText();
    }

    public void setAddAction(EventHandler<ActionEvent> action) {
        btnAdd.setOnAction(action);
    }

    public void setPlayerManager(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public void handleDoubleClick(MouseEvent mouseEvent) {
        if (mouseEvent.getClickCount() == 2) {
            if (lstSection.getItems().getFirst() instanceof Song) {
                Song selectedSong = (Song) lstSection.getSelectionModel().getSelectedItem();
                List<Song> list = lstSection.getItems().stream().map(Song.class::cast).toList();
                int startingIndex = list.indexOf(selectedSong);
                playerManager.setSong(list.get(startingIndex));
                playerManager.clearQueue();

                list.forEach((song) -> {
                    if (list.indexOf(song) > startingIndex) playerManager.addToQueue(song);
                });
            }
        }
    }
}
