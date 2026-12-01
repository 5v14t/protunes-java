package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.bll.PlaylistManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RenamePlaylistController {
    @FXML
    private TextField lblPlaylistTitle;
    PlaylistManager pm = new PlaylistManager();
    ProTunesController ptc;
    private Playlist listToRename;

    public void setPlaylistToRename(Playlist listToRename) {
        this.listToRename = listToRename;
        lblPlaylistTitle.setText(listToRename.getName());
    }

    public void renamePlaylist(){
        pm.renamePlaylist(listToRename, lblPlaylistTitle.getText());
        Stage s = (Stage) lblPlaylistTitle.getScene().getWindow();
        s.close();
    }

    public void setMainController(ProTunesController proTunesController) {
        this.ptc = proTunesController;
    }
}
