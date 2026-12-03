package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class EditSongController {
    @FXML
    private TextField lblTitle;
    @FXML
    private TextField lblArtist;
    @FXML
    private TextField lblGenre;
    @FXML
    private TextField filepath;

    private File selectedFile;
    private Song songToUpdate;
    SongManager sm = new SongManager();

    public EditSongController() {

    }

    @FXML
    private void chooseFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Select Song");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Song Files", "*.mp3", "*.wav"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File f = fc.showOpenDialog(filepath.getScene().getWindow());
        if (f != null) {
            selectedFile = f;
            filepath.setText(f.getAbsolutePath());
        }
    }


    public void setSong(Song song) {
        this.songToUpdate = song;
        lblTitle.setText(songToUpdate.getTitle());
        lblArtist.setText(songToUpdate.getArtist());
        lblGenre.setText(songToUpdate.getGenre());
        filepath.setText(String.valueOf(songToUpdate.getFile().toPath()));
    }

    public void editSong() {
        Stage s = (Stage) lblTitle.getScene().getWindow();
        sm.editSong(songToUpdate, lblTitle.getText(), lblArtist.getText(),
                lblGenre.getText(), selectedFile, s::close);
    }


}
