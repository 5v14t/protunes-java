package com._5v14t.protunes.dal;

import com._5v14t.protunes.be.Song;
import javafx.util.Duration;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and retrieves songs from the ProTunes data store.
 *
 * <p>This class turns saved song details into {@link Song} objects and keeps
 * song deletion, including removal from playlists, as one complete action.</p>
 */
public class SongDAO {
    private final ConnectionManager connectionManager = new ConnectionManager();

    /**
     * Saves a new song using its current title, artist, genre, file, and duration.
     *
     * @param song the song to add to the saved collection
     */
    public void addSong(Song song) {
        String sql = "INSERT INTO Songs (Title, Artist, Genre, Filepath, Duration) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, song.getTitle());
            ps.setString(2, song.getArtist());
            ps.setString(3, song.getGenre());
            ps.setString(4, song.getFile() == null ? null : song.getFile().getName());
            ps.setInt(5, song.getDuration() != null ? (int) song.getDuration().toSeconds() : 0);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Finds one saved song by its identifier.
     *
     * @param id the identifier of the song to load
     * @return the matching song, or {@code null} when no song has that identifier
     */
    public Song getSongById(int id) {
        String sql = "SELECT * FROM Songs WHERE id = ?";
        Song song = null;
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    song = new Song(rs.getString("Title"), rs.getString("Artist"),
                            rs.getString("Genre"), toFile(rs.getString("Filepath")));
                    song.setID(rs.getInt("id"));
                    song.setDuration(Duration.seconds(rs.getInt("Duration")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return song;
    }


    /**
     * Loads every saved song.
     *
     * @return a list of all saved songs
     */
    public List<Song> getAllSongs() {
        String sql = "SELECT * FROM Songs";
        List<Song> songs = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String artist = rs.getString("Artist");
                String title = rs.getString("Title");
                String genre = rs.getString("Genre");
                File file = toFile(rs.getString("Filepath"));
                Song song = new Song(title, artist, genre, file);
                song.setID(rs.getInt("id"));
                song.setDuration(Duration.seconds(rs.getInt("Duration")));

                songs.add(song);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return songs;
    }


    /**
     * Deletes a song and removes every playlist entry that refers to it.
     *
     * <p>The method keeps both parts together so a failed deletion does not
     * leave a playlist pointing at a missing song.</p>
     *
     * @param song the song to delete
     */
    public void deleteSong(Song song) {
        String deleteLinks = "DELETE FROM PlaylistSongs WHERE SongID = ?";
        String deleteSong  = "DELETE FROM Songs WHERE Id = ?";

        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);              // both deletes succeed or neither does
            try (PreparedStatement ps1 = conn.prepareStatement(deleteLinks);
                 PreparedStatement ps2 = conn.prepareStatement(deleteSong)) {
                ps1.setInt(1, song.getId());
                ps1.executeUpdate();
                ps2.setInt(1, song.getId());
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();                    // undo the first delete if the second fails
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Saves the current details of an existing song.
     *
     * @param song the song whose saved details should be replaced
     */
    public void updateSong(Song song) {
        String sql = "UPDATE Songs SET Title = ?, Artist = ?, Genre= ?, Filepath= ?, Duration= ? WHERE Id = ?";

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, song.getTitle());
            ps.setString(2, song.getArtist());
            ps.setString(3, song.getGenre());
            ps.setString(4, song.getFile() == null ? null : song.getFile().getName());
            ps.setInt(5, song.getDuration() != null ? (int) song.getDuration().toSeconds() : 0);
            ps.setInt(6, song.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    /**
     * Turns a saved file name into the local file location used by ProTunes.
     *
     * @param path the saved file name or path
     * @return the matching local file, or {@code null} when no path was saved
     */
    private File toFile(String path) {
        return path == null ? null : new File("songs", new File(path).getName());
    }

}
