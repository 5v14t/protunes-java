package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.bll.PlaylistManager;
import com._5v14t.protunes.ui.components.SectionView;
import com._5v14t.protunes.ui.components.SongCell;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;

import java.io.IOException;

public class ProTunesController {
    @FXML private SectionView<ListCell<Playlist>> sectionPlaylists;
    @FXML private SectionView<SongCell> sectionPlaylist;
    @FXML private SectionView<SongCell> sectionSongs;

    PlaylistManager pm = new PlaylistManager();


    @FXML
    private void initialize() {
        sectionPlaylists.setAddAction(event -> createPlaylist());
        sectionSongs.setAddAction(event -> addSong());

    }

    // TODO
    public void addSong() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ImportSong.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(sectionSongs.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    // TODO
    public void createPlaylist() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("CreatePlaylist.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(sectionPlaylists.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // open fxml window for giving a playlist a name
        // save the playlist
    }
}
