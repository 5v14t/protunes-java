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
    @FXML private SectionView<Playlist> playlistsSection;
    @FXML private SectionView<Song> playlistSongsSection;
    @FXML private TableView<Song> songsTable;
    @FXML private TableColumn<Song, String> titleColumn;
    @FXML private TableColumn<Song, String> genreColumn;
    @FXML private TableColumn<Song, String> artistColumn;
    @FXML private TableColumn<Song, String> durationColumn;
    @FXML private PlayerView playerView;
    @FXML private Label songCountLabel;
    @FXML private TextField filterField;

    private Playlist selectedPlaylist;
    private final PlaylistManager playlistManager = new PlaylistManager();
    private final SongManager songManager = new SongManager();
    private final ObservableList<Song> songs = FXCollections.observableArrayList();
    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();
    private FilteredList<Song> filteredSongs;

    @FXML
    private void initialize() {
        configureSongTableColumns();
        playlistsSection.setAddAction(event -> createPlaylist());
        playlistSongsSection.getListView().setCellFactory(ignored -> new SongCell(this::savePlaylistSongOrder));
        playlistSongsSection.setOnItemDoubleClick(this::playPlaylistSong);
        playlistsSection.getListView().getSelectionModel().selectedItemProperty().addListener((obs, oldPlaylist, newPlaylist) -> {
            showSongsForPlaylist(newPlaylist);
        });

        filteredSongs = new FilteredList<>(songs);
        // SortedList keeps the column-header sorting working
        SortedList<Song> sortedSongs = new SortedList<>(filteredSongs);
        sortedSongs.comparatorProperty().bind(songsTable.comparatorProperty());
        songsTable.setItems(sortedSongs);

        filterField.textProperty().addListener((obs, oldText, newText) -> {
            String query = newText == null ? "" : newText.trim().toLowerCase();
            filteredSongs.setPredicate(song -> query.isEmpty() || matches(song, query));
        });

        songCountLabel.textProperty().bind(Bindings.size(filteredSongs).asString());
        configureContextMenus();


        // Listener for updating the playlist name, at the top of playlistSongsSection
        playlistsSection.getListView().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldPlaylist, newPlaylist) -> {
                    if (newPlaylist != null) {
                        playlistSongsSection.setTitle(newPlaylist.getName());
                    }
                }
        );




        playlistsSection.getListView().setItems(playlists);
        loadPlaylists();
        loadSongs();
    }

    private void configureSongTableColumns() {
        titleColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
        artistColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getArtist()));
        genreColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getGenre()));
        durationColumn.setCellValueFactory(cellData -> {
            Duration duration = cellData.getValue().getDuration();
            if (duration == null) return new SimpleStringProperty("");
            int durationSeconds = (int) duration.toSeconds();
            return new SimpleStringProperty(String.format("%d:%02d", durationSeconds / 60, durationSeconds % 60));
        });
    }

    private void loadPlaylists() {
        int selected = playlistsSection.getListView().getSelectionModel().getSelectedIndex();
        playlists.setAll(playlistManager.getPlaylists());
        playlistsSection.setItemAmount(playlists.size());

        // setAll clears the selection, so restore it
        if (selected >= 0 && selected < playlists.size()) {
            playlistsSection.getListView().getSelectionModel().select(selected);
        }
    }

    private void loadSongs() {
        songs.setAll(songManager.getAllSongs());
        if (selectedPlaylist != null) {
            showSongsForPlaylist(selectedPlaylist); // song titles may have changed or been deleted
        }
    }

    // Add context menu for the Playlist view
    private void configureContextMenus() {
        songsTable.setContextMenu(new SongContextMenu(
                () -> songsTable.getSelectionModel().getSelectedItem(),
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
        ContextMenu playlistContextMenu = new ContextMenu();
        MenuItem deletePlaylistItem = new MenuItem("Delete");
        MenuItem renamePlaylistItem = new MenuItem("Rename");
        playlistContextMenu.getItems().add(deletePlaylistItem);
        playlistContextMenu.getItems().add(renamePlaylistItem);
        deletePlaylistItem.setOnAction(event -> {
            Object selectedItem = playlistsSection.getListView().getSelectionModel().getSelectedItem();
            if (selectedItem instanceof Playlist playlist) {
                deletePlaylist(playlist);
            }});
        renamePlaylistItem.setOnAction(event -> {
            Object selectedItem = playlistsSection.getListView().getSelectionModel().getSelectedItem();
            if (selectedItem instanceof Playlist) {
                renamePlaylist();
            }});
        playlistsSection.getListView().setContextMenu(playlistContextMenu);

        // FOR SONGS ON PLAYLIST
        ContextMenu playlistSongContextMenu = new ContextMenu();
        MenuItem removeSongFromPlaylistItem = new MenuItem("Delete");
        playlistSongContextMenu.getItems().add(removeSongFromPlaylistItem);
        removeSongFromPlaylistItem.setOnAction(event -> {
            Object selectedItem = playlistSongsSection.getListView().getSelectionModel().getSelectedItem();
            if (selectedItem instanceof Song song) {
                removeSongFromPlaylist(song);
            }});
        playlistSongsSection.getListView().setContextMenu(playlistSongContextMenu);
    }

    // METHODS REGARDING SONGS ON PLAYLISTS
    public void addSongToPlaylist(Song song){
        playlistManager.addSongToPlaylist(selectedPlaylist, song);
        showSongsForPlaylist(selectedPlaylist);
    }

    public void addSelectedSongToPlaylist(){
        addSongToPlaylist(songsTable.getSelectionModel().getSelectedItem());
    }

    public void removeSongFromPlaylist(Song song){
        if(selectedPlaylist != null && song != null) {
            playlistManager.removeSongFromPlaylist(selectedPlaylist, song);
            showSongsForPlaylist(selectedPlaylist);
        }
    }

    public void showSongsForPlaylist(Playlist playlist) {
        if (playlist == null) {
            playlistSongsSection.getListView().getItems().clear();
            playlistSongsSection.setItemAmount(0);
            selectedPlaylist = null;
            return;
        }
        playlistSongsSection.getListView().getItems().setAll(playlistManager.getSongsForPlaylist(playlist));
        selectedPlaylist = playlist;
        playlistSongsSection.setItemAmount(playlistSongsSection.getListView().getItems().size());
    }

    private void savePlaylistSongOrder() {
        if (selectedPlaylist == null) return;
        List<Song> ordered = List.copyOf(playlistSongsSection.getListView().getItems());
        playlistManager.savePlaylistOrder(selectedPlaylist, ordered);
    }


    // METHODS REGARDING MANAGING SONGS
    public void addSong() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("SongDialog.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(songsTable.getScene().getWindow());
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
        alert.initOwner(songsTable.getScene().getWindow());


        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            songManager.deleteSong(song);
            loadSongs();
        }
    }

    public void editSong(Song song) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("SongDialog.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            SongController songController = loader.getController();
            songController.setSongToEdit(song);

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initOwner(songsTable.getScene().getWindow());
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
            stage.initOwner(playlistsSection.getScene().getWindow());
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

            PlaylistController playlistController = loader.getController();
            Playlist playlistToRename = playlistsSection.getListView().getSelectionModel().getSelectedItem();
            playlistController.setPlaylistToEdit(playlistToRename);

            stage.setScene(scene);
            stage.initOwner(playlistsSection.getScene().getWindow());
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
        alert.initOwner(playlistsSection.getScene().getWindow());

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            playlistManager.deletePlaylist(playlist);   // use whatever your PlaylistManager method is called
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
                    songsTable.getSelectionModel().getSelectedItem(),
                    List.copyOf(songsTable.getItems())
            );
        }
    }

    private void playPlaylistSong(Song selectedSong) {
        playSongAndQueueFollowingSongs(
                selectedSong,
                List.copyOf(playlistSongsSection.getListView().getItems())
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
