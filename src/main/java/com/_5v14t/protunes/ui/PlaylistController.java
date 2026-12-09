package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.bll.PlaylistManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PlaylistController {
    @FXML
    private TextField lblPlaylistTitle;

    private final PlaylistManager pm = new PlaylistManager();
    private Playlist listToRename; // null means "create new"

    // Only call this when renaming
    public void setPlaylistToRename(Playlist listToRename) {
        this.listToRename = listToRename;
        lblPlaylistTitle.setText(listToRename.getName());
    }

    @FXML
    private void save() {
        String title = lblPlaylistTitle.getText();
        if (title.isEmpty()) return;

        if (listToRename == null) {
            pm.createPlaylist(title);
        } else {
            pm.renamePlaylist(listToRename, title);
        }

        Stage stage = (Stage) lblPlaylistTitle.getScene().getWindow();
        stage.close();
    }
}