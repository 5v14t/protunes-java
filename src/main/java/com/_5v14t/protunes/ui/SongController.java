package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.SongManager;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * Controls the window used to add a new song or edit an existing one.
 *
 * <p>It keeps the entered details and selected file together, then asks the
 * song manager to create or update the song when the user saves.</p>
 */
public class SongController {
    @FXML private TextField titleField;
    @FXML private TextField artistField;
    @FXML private TextField genreField;
    @FXML private TextField filePathField;

    private final SongManager songManager = new SongManager();
    private File selectedFile;
    private Song songBeingEdited; // null means "import new song"

    /**
     * Prepares this window to edit an existing song.
     *
     * <p>The current song details are copied into the fields so the user can
     * change only what is needed.</p>
     *
     * @param song the existing song to edit
     */
    public void setSongToEdit(Song song) {
        this.songBeingEdited = song;
        titleField.setText(song.getTitle());
        artistField.setText(song.getArtist());
        genreField.setText(song.getGenre());
        filePathField.setText(String.valueOf(song.getFile().toPath()));
    }

    /**
     * Opens a file chooser and remembers the audio file selected by the user.
     *
     * <p>If the user cancels the chooser, the current selection is left
     * unchanged.</p>
     */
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

    /**
     * Saves the entered song details.
     *
     * <p>For a new song, a title and audio file are required. For an existing
     * song, the chosen file is optional and the window closes after the save
     * finishes.</p>
     */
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
