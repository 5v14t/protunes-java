package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class ImportSongController {
    private final SongManager sm = new SongManager();

    @FXML private TextField lblArtist;
    @FXML private TextField lblTitle;
    @FXML private TextField lblGenre;
    @FXML private TextField filepath;

    private File selectedFile;
    private MediaPlayer durationReader;


    // Browse button: only picks the file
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

    // Add/Save button: only saves the song
    @FXML
    private void addNewSong() {
        if (selectedFile == null || lblTitle.getText().isBlank()) {
            return;
        }

        Stage s = (Stage) lblArtist.getScene().getWindow();
        sm.createNewSong(lblTitle.getText(), lblArtist.getText(),
                lblGenre.getText(), selectedFile, s::close);

    }
}