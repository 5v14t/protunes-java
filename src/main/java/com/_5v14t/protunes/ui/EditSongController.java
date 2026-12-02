package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditSongController {
    @FXML
    private TextField lblTitle;
    @FXML
    private TextField lblArtist;
    @FXML
    private TextField lblGenre;

    private Song songToUpdate;
    SongManager sm = new SongManager();

    public EditSongController() {

    }

    public void setSong(Song song) {
        this.songToUpdate = song;
        lblTitle.setText(songToUpdate.getTitle());
        lblArtist.setText(songToUpdate.getArtist());
        lblGenre.setText(songToUpdate.getGenre());
    }

    public void editSong() {
        sm.editSong(songToUpdate, lblTitle.getText(), lblArtist.getText(), lblGenre.getText());
        Stage s = (Stage) lblTitle.getScene().getWindow();
        s.close();
    }


}
