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

/**
 * Controls the main ProTunes window.
 *
 * <p>The controller connects the song table, playlist sections, dialogs,
 * search field, context menus, and player actions so that user choices are
 * reflected across the screen.</p>
 */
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

    /**
     * Connects the main layout to its data, controls, and user actions.
     *
     * <p>This method runs when the main window is loaded. It prepares the
     * table, playlist sections, search, context menus, and initial lists.</p>
     */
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

    /**
     * Sets up the song-table columns and formats each song's duration for display.
     */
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

    /**
     * Reloads the playlist list while keeping the user's current selection when possible.
     */
    private void loadPlaylists() {
        int selected = playlistsSection.getListView().getSelectionModel().getSelectedIndex();
        playlists.setAll(playlistManager.getPlaylists());
        playlistsSection.setItemAmount(playlists.size());

        // setAll clears the selection, so restore it
        if (selected >= 0 && selected < playlists.size()) {
            playlistsSection.getListView().getSelectionModel().select(selected);
        }
    }

    /**
     * Reloads the song table and refreshes the open playlist when one is selected.
     */
    private void loadSongs() {
        songs.setAll(songManager.getAllSongs());
        if (selectedPlaylist != null) {
            showSongsForPlaylist(selectedPlaylist); // song titles may have changed or been deleted
        }
    }

    /**
     * Creates the right-click menus used for songs, playlists, and the player.
     */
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

    /**
     * Adds a song to the selected playlist and refreshes that playlist's list.
     *
     * @param song the song to add to the selected playlist
     */
    public void addSongToPlaylist(Song song){
        playlistManager.addSongToPlaylist(selectedPlaylist, song);
        showSongsForPlaylist(selectedPlaylist);
    }

    /**
     * Adds the song currently selected in the song table to the selected playlist.
     */
    public void addSelectedSongToPlaylist(){
        addSongToPlaylist(songsTable.getSelectionModel().getSelectedItem());
    }

    /**
     * Removes a song from the selected playlist and refreshes the displayed list.
     *
     * @param song the song to remove from the selected playlist
     */
    public void removeSongFromPlaylist(Song song){
        if(selectedPlaylist != null && song != null) {
            playlistManager.removeSongFromPlaylist(selectedPlaylist, song);
            showSongsForPlaylist(selectedPlaylist);
        }
    }

    /**
     * Shows the songs for one playlist in the playlist-song section.
     *
     * <p>When no playlist is supplied, the section is cleared and no playlist
     * remains selected.</p>
     *
     * @param playlist the playlist to show, or {@code null} to clear the section
     */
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

    /**
     * Saves the current drag-and-drop order of the selected playlist's songs.
     */
    private void savePlaylistSongOrder() {
        if (selectedPlaylist == null) return;
        List<Song> ordered = List.copyOf(playlistSongsSection.getListView().getItems());
        playlistManager.savePlaylistOrder(selectedPlaylist, ordered);
    }


    /**
     * Opens the window for adding a song and refreshes the table afterward.
     */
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

    /**
     * Asks the user to confirm deletion of a song, then removes it when confirmed.
     *
     * @param song the song the user wants to delete
     */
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

    /**
     * Opens the song-editing window with the selected song's current details.
     *
     * @param song the song to edit
     */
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


    /**
     * Opens the window for creating a playlist and refreshes the playlist list afterward.
     */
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

    /**
     * Opens the rename window for the currently selected playlist.
     */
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

    /**
     * Asks the user to confirm deletion of a playlist, then removes it when confirmed.
     *
     * @param playlist the playlist the user wants to delete
     */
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


    /**
     * Checks whether a song contains every word from a search query.
     *
     * <p>The title, artist, and genre are searched together, so a user can
     * find a song using any combination of those details.</p>
     *
     * @param song the song to check
     * @param query the prepared search text
     * @return {@code true} when the song matches every search word; otherwise {@code false}
     */
    private boolean matches(Song song, String query) {
        String text = (nullToEmpty(song.getTitle()) + " "
                + nullToEmpty(song.getArtist()) + " "
                + nullToEmpty(song.getGenre())).toLowerCase();
        for (String word : query.split("\\s+")) {
            if (!text.contains(word)) return false;
        }
        return true;
    }

    /**
     * Replaces a missing text value with an empty string for safe searching.
     *
     * @param s the text value to prepare
     * @return the original text, or an empty string when the value is {@code null}
     */
    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    /**
     * Starts the song double-clicked in the main table and queues the songs below it.
     *
     * @param mouseEvent the click that occurred in the main song table
     */
    public void handleDoubleClick(MouseEvent mouseEvent) {
        if (mouseEvent.getClickCount() == 2) {
            playSongAndQueueFollowingSongs(
                    songsTable.getSelectionModel().getSelectedItem(),
                    List.copyOf(songsTable.getItems())
            );
        }
    }

    /**
     * Starts a song double-clicked in a playlist and queues the remaining playlist songs.
     *
     * @param selectedSong the playlist song selected by the user
     */
    private void playPlaylistSong(Song selectedSong) {
        playSongAndQueueFollowingSongs(
                selectedSong,
                List.copyOf(playlistSongsSection.getListView().getItems())
        );
    }

    /**
     * Starts one song and replaces the waiting queue with every song after it.
     *
     * @param selectedSong the song that should start playing
     * @param songList the ordered list from which following songs should be queued
     */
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
