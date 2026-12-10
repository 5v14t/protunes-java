package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.bll.PlaylistManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controls the small window used to create or rename a playlist.
 *
 * <p>The controller decides whether the entered name creates a new playlist
 * or updates the playlist supplied for editing.</p>
 */
public class PlaylistController {
    @FXML
    private TextField playlistTitleField;

    private final PlaylistManager playlistManager = new PlaylistManager();
    private Playlist playlistBeingEdited; // null means "create new"

    /**
     * Prepares this window to rename an existing playlist.
     *
     * <p>The playlist's current name is placed in the text field so the user
     * can adjust it before saving.</p>
     *
     * @param playlist the existing playlist to edit
     */
    public void setPlaylistToEdit(Playlist playlist) {
        this.playlistBeingEdited = playlist;
        playlistTitleField.setText(playlist.getName());
    }

    /**
     * Saves the name currently entered in the window.
     *
     * <p>An empty name is ignored. Otherwise the method creates a new playlist
     * or renames the playlist being edited, then closes the window.</p>
     */
    @FXML
    private void save() {
        String title = playlistTitleField.getText();
        if (title.isEmpty()) return;

        if (playlistBeingEdited == null) {
            playlistManager.createPlaylist(title);
        } else {
            playlistManager.renamePlaylist(playlistBeingEdited, title);
        }

        Stage stage = (Stage) playlistTitleField.getScene().getWindow();
        stage.close();
    }
}
