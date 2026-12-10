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
 * Displays one titled list section in the ProTunes interface.
 *
 * <p>A section contains a title, item count, list of one item type, and an
 * optional action button. It does not decide what its items mean, so the same
 * view can display playlists, songs, or another item type.</p>
 *
 * @param <T> the type of item shown in this section's list
 */
public class SectionView<T> extends StackPane {
    @FXML private Label             lblSectionTitle;
    @FXML private Label             lblItemsInSection;
    @FXML private ListView<T>       lstSection;
    @FXML private Button            btnAdd;

    /**
     * Creates the section and loads its visual layout.
     */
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

    /**
     * Sets the title displayed at the top of this section.
     *
     * @param title the text to display as the section title
     */
    public void setTitle(String title) {
        lblSectionTitle.setText(title);
    }

    /**
     * Returns the title displayed at the top of this section.
     *
     * @return the current section title
     */
    public String getTitle() {
        return lblSectionTitle.getText();
    }

    /**
     * Updates the number shown beside the section title.
     *
     * @param amount the number of items currently represented by the section
     */
    public void setItemAmount(int amount) {
        lblItemsInSection.setText(String.valueOf(amount));
    }

    /**
     * Shows or hides the section's action button.
     *
     * @param visibility {@code true} to show the button; {@code false} to hide it
     */
    public void setShowButton(boolean visibility) {
        btnAdd.setVisible(visibility);
    }

    /**
     * Reports whether the section's action button is visible.
     *
     * @return {@code true} when the button is visible; otherwise {@code false}
     */
    public boolean getShowButton() {
        return btnAdd.isVisible();
    }

    /**
     * Returns the list used to display this section's items.
     *
     * @return the list view owned by this section
     */
    public ListView<T> getListView () {
        return lstSection;
    }

    /**
     * Sets the label displayed on the section's action button.
     *
     * @param text the button label to display
     */
    public void setButtonText(String text) {
        btnAdd.setText(text);
    }

    /**
     * Returns the label displayed on the section's action button.
     *
     * @return the current button label
     */
    public String getButtonText() {
        return btnAdd.getText();
    }

    /**
     * Sets the action that runs when the section's button is pressed.
     *
     * @param action the action to run for a button press
     */
    public void setAddAction(EventHandler<ActionEvent> action) {
        btnAdd.setOnAction(action);
    }

    /**
     * Sets the action that runs when a selected item is double-clicked.
     *
     * <p>The action runs only for a real selected item, not for an empty area
     * of the list.</p>
     *
     * @param action the action to run with the selected item
     */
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
