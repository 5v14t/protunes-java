package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class SongController {
    @FXML private TextField lblTitle;
    @FXML private TextField lblArtist;
    @FXML private TextField lblGenre;
    @FXML private TextField filepath;

    private final SongManager sm = new SongManager();
    private File selectedFile;
    private Song songToUpdate; // null means "import new song"

    // Only call this when editing
    public void setSong(Song song) {
        this.songToUpdate = song;
        lblTitle.setText(song.getTitle());
        lblArtist.setText(song.getArtist());
        lblGenre.setText(song.getGenre());
        filepath.setText(String.valueOf(song.getFile().toPath()));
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

    @FXML
    private void save() {
        if (lblTitle.getText().isBlank()) return;

        Stage stage = (Stage) lblTitle.getScene().getWindow();

        if (songToUpdate == null) {
            if (selectedFile == null) return; // a new song needs a file
            sm.createNewSong(lblTitle.getText(), lblArtist.getText(),
                    lblGenre.getText(), selectedFile, stage::close);
        } else {
            sm.editSong(songToUpdate, lblTitle.getText(), lblArtist.getText(),
                    lblGenre.getText(), selectedFile, stage::close);
        }
    }
}