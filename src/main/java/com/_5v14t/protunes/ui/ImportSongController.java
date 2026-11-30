package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ImportSongController {
        SongManager sm = new SongManager();

        @FXML
        private TextField lblArtist;
        @FXML
        private TextField lblTitle;
        @FXML
        private TextField lblGenre;


        public void addNewSong() {
            Song song = new Song(lblTitle.getText(), lblArtist.getText(), lblGenre.getText());
            sm.createNewSong(song);
            lblTitle.clear();
            lblArtist.clear();
            lblGenre.clear();
            Stage s = (Stage) lblArtist.getScene().getWindow();
            s.close();

        }


}
