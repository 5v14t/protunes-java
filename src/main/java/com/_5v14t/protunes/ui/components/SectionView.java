package com._5v14t.protunes.ui.components;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.function.Consumer;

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
        setTitle("");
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

    public void setOnItemDoubleClick(Consumer<T> action) {
        lstSection.setOnMouseClicked(mouseEvent -> {
            if (mouseEvent.getClickCount() != 2) {
                return;
            }

            T selectedItem = lstSection.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                action.accept(selectedItem);
            }
        });
    }
}
