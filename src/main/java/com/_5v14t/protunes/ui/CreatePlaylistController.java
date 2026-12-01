package com._5v14t.protunes.ui;

import com._5v14t.protunes.bll.PlaylistManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CreatePlaylistController {
    @FXML
    private TextField lblPlaylistTitle;

    public void createNewPlaylist(){
        PlaylistManager pm = new PlaylistManager();
        if(!lblPlaylistTitle.getText().isEmpty()) {
            pm.createPlaylist(lblPlaylistTitle.getText());
            Stage stage = (Stage) lblPlaylistTitle.getScene().getWindow();
            stage.close();
        }
    }
}
