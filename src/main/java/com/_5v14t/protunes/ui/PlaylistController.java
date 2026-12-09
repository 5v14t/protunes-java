package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.bll.PlaylistManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PlaylistController {
    @FXML
    private TextField playlistTitleField;

    private final PlaylistManager playlistManager = new PlaylistManager();
    private Playlist playlistBeingEdited; // null means "create new"

    // Only call this when renaming
    public void setPlaylistToEdit(Playlist playlist) {
        this.playlistBeingEdited = playlist;
        playlistTitleField.setText(playlist.getName());
    }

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
