package com._5v14t.protunes.dal;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves the relationship between playlists and songs.
 *
 * <p>It loads a playlist's songs, adds or removes a song from a playlist, and
 * preserves the order chosen by the user.</p>
 */
public class PlaylistSongDAO {
    private final ConnectionManager connectionManager = new ConnectionManager();
    private final SongDAO songDao = new SongDAO();

    /**
     * Loads the songs belonging to one playlist in their saved order.
     *
     * @param playlist the playlist whose songs should be loaded
     * @return the playlist's songs in order, or an empty list when it has no songs
     */
    public List<Song> getSongsForPlaylist(Playlist playlist) {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT SongID FROM PlaylistSongs WHERE PlaylistID = ? ORDER BY Position";

        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlist.getId());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    songs.add(songDao.getSongById(resultSet.getInt("SongID")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return songs;
    }

    /**
     * Adds a song to the end of a playlist.
     *
     * @param playlist the playlist that should receive the song
     * @param song the song to add
     */
    public void addSongToPlaylist(Playlist playlist, Song song) {
        String sql = "INSERT INTO PlaylistSongs (PlaylistID, SongID, Position) "
                + "VALUES (?, ?, (SELECT ISNULL(MAX(Position), -1) + 1 "
                + "FROM PlaylistSongs WHERE PlaylistID = ?))";

        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlist.getId());
            statement.setInt(2, song.getId());
            statement.setInt(3, playlist.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Removes one song from one playlist while keeping the song available elsewhere.
     *
     * @param playlist the playlist from which to remove the song
     * @param song the song to remove
     */
    public void removeSongFromPlaylist(Playlist playlist, Song song) {
        String sql = "DELETE FROM PlaylistSongs WHERE PlaylistID = ? AND SongID = ?";

        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlist.getId());
            statement.setInt(2, song.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Stores a playlist's song order exactly as it appears in the supplied list.
     *
     * @param playlist the playlist whose order should be saved
     * @param orderedSongs the songs in the order chosen by the user
     */
    public void saveOrder(Playlist playlist, List<Song> orderedSongs) {
        String sql = "UPDATE PlaylistSongs SET Position = ? WHERE PlaylistID = ? AND SongID = ?";

        try (Connection connection = connectionManager.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (int index = 0; index < orderedSongs.size(); index++) {
                    statement.setInt(1, index);
                    statement.setInt(2, playlist.getId());
                    statement.setInt(3, orderedSongs.get(index).getId());
                    statement.addBatch();
                }

                statement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
