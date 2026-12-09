package com._5v14t.protunes.dal;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistSongDAO {
    private final ConnectionManager connectionManager = new ConnectionManager();
    private final SongDAO songDao = new SongDAO();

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
