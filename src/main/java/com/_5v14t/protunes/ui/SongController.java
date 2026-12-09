package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class SongController {
    @FXML private TextField titleField;
    @FXML private TextField artistField;
    @FXML private TextField genreField;
    @FXML private TextField filePathField;

    private final SongManager songManager = new SongManager();
    private File selectedFile;
    private Song songBeingEdited; // null means "import new song"

    // Only call this when editing
    public void setSongToEdit(Song song) {
        this.songBeingEdited = song;
        titleField.setText(song.getTitle());
        artistField.setText(song.getArtist());
        genreField.setText(song.getGenre());
        filePathField.setText(String.valueOf(song.getFile().toPath()));
    }

    @FXML
    private void chooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Song");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Song Files", "*.mp3", "*.wav"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File chosenFile = fileChooser.showOpenDialog(filePathField.getScene().getWindow());
        if (chosenFile != null) {
            selectedFile = chosenFile;
            filePathField.setText(chosenFile.getAbsolutePath());
        }
    }

    @FXML
    private void save() {
        if (titleField.getText().isBlank()) return;

        Stage stage = (Stage) titleField.getScene().getWindow();

        if (songBeingEdited == null) {
            if (selectedFile == null) return; // a new song needs a file
            songManager.createSong(titleField.getText(), artistField.getText(),
                    genreField.getText(), selectedFile, stage::close);
        } else {
            songManager.updateSong(songBeingEdited, titleField.getText(), artistField.getText(),
                    genreField.getText(), selectedFile, stage::close);
        }
    }
}
