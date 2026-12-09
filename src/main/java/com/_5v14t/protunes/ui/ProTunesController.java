package com._5v14t.protunes.ui;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.bll.PlayerManager;
import com._5v14t.protunes.bll.PlaylistManager;
import com._5v14t.protunes.bll.SongManager;
import com._5v14t.protunes.ui.components.PlayerView;
import com._5v14t.protunes.ui.components.SectionView;
import com._5v14t.protunes.ui.components.SongCell;
import com._5v14t.protunes.ui.components.SongContextMenu;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.List;

public class ProTunesController {
    @FXML private SectionView<Playlist> sectionPlaylists;
    @FXML private SectionView<Song> sectionPlaylist;
    @FXML private TableView<Song> tableSongs;
    @FXML private TableColumn<Song, String> colTitle;
    @FXML private TableColumn<Song, String> colGenre;
    @FXML private TableColumn<Song, String> colArtist;
    @FXML private TableColumn<Song, String> colDuration;
    @FXML private PlayerView playerView;
    @FXML private Label lblItemsInSection;
    @FXML private TextField filterField;

    Playlist selectedPlaylist;
    PlaylistManager pm = new PlaylistManager();
    SongManager sm = new SongManager();
    private final ObservableList<Song> songs = FXCollections.observableArrayList();
    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();
    private FilteredList<Song> filteredSongs;

    @FXML
    private void initialize() {
        setupColumns();
        sectionPlaylists.setAddAction(event -> createPlaylist());
        sectionPlaylist.getListView().setCellFactory(param -> new SongCell(this::saveOrder));
        sectionPlaylist.setOnItemDoubleClick(this::playPlaylistSong);
        sectionPlaylists.getListView().getSelectionModel().selectedItemProperty().addListener((obs, oldPlaylist, newPlaylist) -> {
            showPlaylist(newPlaylist);
        });

        filteredSongs = new FilteredList<>(songs);
        // SortedList keeps the column-header sorting working
        SortedList<Song> sortedSongs = new SortedList<>(filteredSongs);
        sortedSongs.comparatorProperty().bind(tableSongs.comparatorProperty());
        tableSongs.setItems(sortedSongs);

        filterField.textProperty().addListener((obs, oldText, newText) -> {
            String query = newText == null ? "" : newText.trim().toLowerCase();
            filteredSongs.setPredicate(song -> query.isEmpty() || matches(song, query));
        });

        lblItemsInSection.textProperty().bind(Bindings.size(filteredSongs).asString());
        setupContextMenus();


        // Listener for updating the playlist name, at the top of sectionPlaylist
        sectionPlaylists.getListView().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldPlaylist, newPlaylist) -> {
                    if (newPlaylist != null) {
                        sectionPlaylist.setTitle(newPlaylist.getName());
                    }
                }
        );




        sectionPlaylists.getListView().setItems(playlists);
        loadPlaylists();
        loadSongs();
    }

    private void setupColumns() {
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        colArtist.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArtist()));
        colGenre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenre()));
        colDuration.setCellValueFactory(c -> {
            Duration d = c.getValue().getDuration();
            if (d == null || d.isUnknown()) return new SimpleStringProperty("");
            int s = (int) d.toSeconds();
            return new SimpleStringProperty(String.format("%d:%02d", s / 60, s % 60));
        });
    }

    private void loadPlaylists() {
        int selected = sectionPlaylists.getListView().getSelectionModel().getSelectedIndex();
        playlists.setAll(pm.getPlaylists());
        sectionPlaylists.setItemAmount(playlists.size());

        // setAll clears the selection, so restore it
        if (selected >= 0 && selected < playlists.size()) {
            sectionPlaylists.getListView().getSelectionModel().select(selected);
        }
    }

    private void loadSongs() {
        songs.setAll(sm.getAllSongs());
        if (selectedPlaylist != null) {
            showPlaylist(selectedPlaylist); // song titles may have changed or been deleted
        }
    }

    // Add context menu for the Playlist view
    private void setupContextMenus() {
        tableSongs.setContextMenu(new SongContextMenu(
                () -> tableSongs.getSelectionModel().getSelectedItem(),
                this::deleteSong,
                this::editSong,
                this::addSongToPlaylist,
                PlayerManager::queueNext,
                PlayerManager::addToQueue
        ).create());

        playerView.setSongMenu(new SongContextMenu(
                PlayerManager::getCurrentSong,
                this::deleteSong,
                this::editSong,
                this::addSongToPlaylist,
                PlayerManager::queueNext,
                PlayerManager::addToQueue
        ).create());

        // FOR PLAYLISTS
        ContextMenu plMenu = new ContextMenu();
        MenuItem delete = new MenuItem("Delete");
        MenuItem rename = new MenuItem("Rename");
        plMenu.getItems().add(delete);
        plMenu.getItems().add(rename);
        delete.setOnAction(event -> {
            Object selected = sectionPlaylists.getListView().getSelectionModel().getSelectedItem();
            if (selected instanceof Playlist playlist) {
                deletePlaylist(playlist);
            }});
        rename.setOnAction(event -> {
            Object selected = sectionPlaylists.getListView().getSelectionModel().getSelectedItem();
            if (selected instanceof Playlist) {
                renamePlaylist();
            }});
        sectionPlaylists.getListView().setContextMenu(plMenu);

        // FOR SONGS ON PLAYLIST
        ContextMenu linkMenu = new ContextMenu();
        MenuItem deleteLink = new MenuItem("Delete");
        linkMenu.getItems().add(deleteLink);
        deleteLink.setOnAction(event -> {
            Object selected = sectionPlaylist.getListView().getSelectionModel().getSelectedItem();
            if (selected instanceof Song song) {
                removeFromPlaylist(song);
            }});
        sectionPlaylist.getListView().setContextMenu(linkMenu);
    }

    // METHODS REGARDING SONGS ON PLAYLISTS
    public void addSongToPlaylist(Song song){
        pm.addSongToPlaylist(selectedPlaylist, song);
        showPlaylist(selectedPlaylist);
    }

    public void addSelectedSongToPlaylist(){
        addSongToPlaylist(tableSongs.getSelectionModel().getSelectedItem());
    }

    public void removeFromPlaylist(Song song){
        if(selectedPlaylist != null && song != null) {
            pm.removeSongFromPlaylist(selectedPlaylist, song);
            showPlaylist(selectedPlaylist);
        }
    }

    public void showPlaylist(Playlist playlist) {
        if (playlist == null) {
            sectionPlaylist.getListView().getItems().clear();
            sectionPlaylist.setItemAmount(0);
            selectedPlaylist = null;
            return;
        }
        sectionPlaylist.getListView().getItems().setAll(pm.getSongsOnPlaylist(playlist));
        selectedPlaylist = playlist;
        sectionPlaylist.setItemAmount(sectionPlaylist.getListView().getItems().size());
    }

    private void saveOrder() {
        if (selectedPlaylist == null) return;
        List<Song> ordered = List.copyOf(sectionPlaylist.getListView().getItems());
        pm.savePlaylistOrder(selectedPlaylist, ordered);
    }


    // METHODS REGARDING MANAGING SONGS
    public void addSong() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("SongDialog.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(tableSongs.getScene().getWindow());
            stage.showAndWait();
            loadSongs();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public void deleteSong(Song song) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Song");
        alert.setHeaderText(null);
        alert.setContentText("Delete \"" + song + "\"?");
        alert.initOwner(tableSongs.getScene().getWindow());


        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            sm.deleteSong(song);
            loadSongs();
        }
    }

    public void editSong(Song song) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("SongDialog.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            SongController ctrl = loader.getController();
            ctrl.setSong(song);

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(tableSongs.getScene().getWindow());
            stage.showAndWait();
            loadSongs();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // open fxml window for giving a playlist a name
        // save the playlist

    }


    // METHODS REGARDING MANAGING PLAYLISTS
    public void createPlaylist() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("PlaylistDialog.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(sectionPlaylists.getScene().getWindow());
            stage.showAndWait();
            loadPlaylists();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // open fxml window for giving a playlist a name
        // save the playlist

    }

    public void renamePlaylist() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("PlaylistDialog.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();

            PlaylistController ctrl = loader.getController();
            Playlist listToRename = sectionPlaylists.getListView().getSelectionModel().getSelectedItem();
            ctrl.setPlaylistToRename(listToRename);

            stage.setScene(scene);
            stage.initOwner(sectionPlaylists.getScene().getWindow());
            stage.showAndWait();
            loadPlaylists();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // TODO
    public void deletePlaylist(Playlist playlist) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete playlist");
        alert.setHeaderText(null);
        alert.setContentText("Delete \"" + playlist + "\"?");
        alert.initOwner(sectionPlaylists.getScene().getWindow());

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            pm.deletePlaylist(playlist);   // use whatever your PlaylistManager method is called
            loadPlaylists();
        }

    }


    private boolean matches(Song song, String query) {
        String text = (nullToEmpty(song.getTitle()) + " "
                + nullToEmpty(song.getArtist()) + " "
                + nullToEmpty(song.getGenre())).toLowerCase();
        for (String word : query.split("\\s+")) {
            if (!text.contains(word)) return false;
        }
        return true;
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    // PLAYING MUSIC
    public void handleDoubleClick(MouseEvent mouseEvent) {
        if (mouseEvent.getClickCount() == 2) {
            playSongAndQueueFollowingSongs(
                    tableSongs.getSelectionModel().getSelectedItem(),
                    List.copyOf(tableSongs.getItems())
            );
        }
    }

    private void playPlaylistSong(Song selectedSong) {
        playSongAndQueueFollowingSongs(
                selectedSong,
                List.copyOf(sectionPlaylist.getListView().getItems())
        );
    }

    private void playSongAndQueueFollowingSongs(Song selectedSong, List<Song> songList) {
        if (selectedSong == null) {
            return;
        }

        int startingIndex = songList.indexOf(selectedSong);
        if (startingIndex < 0) {
            return;
        }

        PlayerManager.setSong(selectedSong);
        PlayerManager.clearQueue();

        for (int index = startingIndex + 1; index < songList.size(); index++) {
            PlayerManager.addToQueue(songList.get(index));
        }
    }
}
