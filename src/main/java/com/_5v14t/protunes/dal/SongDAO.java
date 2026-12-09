package com._5v14t.protunes.dal;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Duration;

import java.io.File;
import java.sql.*;

public class SongDAO {
    private final ConnectionManager cm = new ConnectionManager();

    public void addSong(Song song) {
        String sql = "INSERT INTO Songs (Title, Artist, Genre, Filepath, Duration) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = cm.getConnection();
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

    public Song getSongById(int id) {
        String sql = "SELECT * FROM Songs WHERE id = ?";
        Song song = null;
        try (Connection conn = cm.getConnection();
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


    public ObservableList<Song> getAllSongs() {
        String sql = "SELECT * FROM Songs";
        ObservableList<Song> songs = FXCollections.observableArrayList();
        try (Connection conn = cm.getConnection();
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


    public void deleteSong(Song song) {
        String deleteLinks = "DELETE FROM PlaylistSongs WHERE SongID = ?";
        String deleteSong  = "DELETE FROM Songs WHERE Id = ?";

        try (Connection conn = cm.getConnection()) {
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

    public void updateDatabaseSong(Song song) {
        String sql = "UPDATE Songs SET Title = ?, Artist = ?, Genre= ?, Filepath= ?, Duration= ? WHERE Id = ?";

        try (Connection conn = cm.getConnection();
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



    public void newLink(Playlist playlist, Song song) {
        String sql = "INSERT INTO PlaylistSongs (PlaylistID, SongID, Position) " +
                "VALUES (?, ?, (SELECT ISNULL(MAX(Position), -1) + 1 FROM PlaylistSongs WHERE PlaylistID = ?))";

        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, playlist.getId());
            ps.setInt(2, song.getId());
            ps.setInt(3, playlist.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    public void removeLink(Playlist pl, Song song) {
        String sql = "DELETE FROM PlaylistSongs WHERE PlaylistID = ? AND SongID = ?";

        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pl.getId());
            ps.setInt(2, song.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private File toFile(String path) {
        return path == null ? null : new File("songs", new File(path).getName());
    }

}
