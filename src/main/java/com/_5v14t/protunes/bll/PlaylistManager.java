package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.PlaylistDAO;
import com._5v14t.protunes.dal.PlaylistSongDAO;

import java.util.List;

/**
 * Handles playlist actions requested by the user interface.
 *
 * <p>This class keeps playlist-related decisions in one place: creating,
 * renaming, deleting, loading, reordering, and changing a playlist's songs.</p>
 */
public class PlaylistManager {
    private final PlaylistDAO playlistDao = new PlaylistDAO();
    private final PlaylistSongDAO playlistSongDao = new PlaylistSongDAO();

    /**
     * Creates a new empty playlist with the supplied name.
     *
     * @param name the name to show for the new playlist
     */
    public void createPlaylist(String name){
        playlistDao.addPlaylist(name);
    }

    /**
     * Deletes a playlist and removes its song membership entries.
     *
     * @param playlist the playlist to remove
     */
    public void deletePlaylist(Playlist playlist){
        playlistDao.deletePlaylist(playlist);
    }

    /**
     * Returns the songs in a playlist in their saved order.
     *
     * <p>Each returned song is given its available cover artwork before the
     * list is handed to the interface.</p>
     *
     * @param playlist the playlist whose songs should be loaded
     * @return the playlist's songs in display order, or an empty list when it has no songs
     */
    public List<Song> getSongsForPlaylist(Playlist playlist){
        List<Song> songs = playlistSongDao.getSongsForPlaylist(playlist);
        songs.forEach(song -> song.setArtwork(SongMetadataReader.getImage(song)));
        return songs;
    }

    /**
     * Changes the displayed name of a playlist.
     *
     * @param playlist the playlist to rename
     * @param newName the name that should replace the current one
     */
    public void renamePlaylist(Playlist playlist, String newName){
        playlistDao.updatePlaylist(playlist, newName);
    }

    /**
     * Returns every saved playlist.
     *
     * @return a list of all playlists available in ProTunes
     */
    public List<Playlist> getPlaylists(){
        return playlistDao.getAllPlaylists();
    }

    /**
     * Saves the order in which songs appear in a playlist.
     *
     * @param playlist the playlist whose order should be saved
     * @param orderedSongs the songs in the order chosen by the user
     */
    public void savePlaylistOrder(Playlist playlist, List<Song> orderedSongs) {
        playlistSongDao.saveOrder(playlist, orderedSongs);
    }

    /**
     * Adds a song to the end of a playlist.
     *
     * @param playlist the playlist that should receive the song
     * @param song the song to add
     */
    public void addSongToPlaylist(Playlist playlist, Song song) {
        playlistSongDao.addSongToPlaylist(playlist, song);
    }

    /**
     * Removes a song from one playlist without deleting the song itself.
     *
     * @param playlist the playlist from which the song should be removed
     * @param song the song to remove from that playlist
     */
    public void removeSongFromPlaylist(Playlist playlist, Song song) {
        playlistSongDao.removeSongFromPlaylist(playlist, song);
    }
}
