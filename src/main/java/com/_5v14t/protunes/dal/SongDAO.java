package com._5v14t.protunes.dal;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;

public class SongDAO {
    private final ConnectionManager cm = new ConnectionManager();

    public void addSong(Song song) {
        String sql = "INSERT INTO Songs (Title, Artist, Genre, Filepath, Duration) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, song.getTitle());
            ps.setString(2, song.getArtist());
            ps.setString(3, song.getGenre());
            ps.setString(4, song.getFile().getAbsolutePath());
            ps.setInt(5, song.getDurationSeconds());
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
                    song = new Song(rs.getInt("id"), rs.getString("Title"), rs.getString("Artist"),
                            rs.getString("Genre"), toFile(rs.getString("Filepath")), rs.getInt("Duration"));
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
                int id = rs.getInt("id");
                String artist = rs.getString("Artist");
                String title = rs.getString("Title");
                String genre = rs.getString("Genre");
                File file = toFile(rs.getString("Filepath"));
                songs.add(new Song(id, title, artist, genre, file, rs.getInt("Duration")));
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
            ps.setString(4, song.getFile() == null ? null : song.getFile().getAbsolutePath());
            ps.setInt(5, song.getDurationSeconds());
            ps.setInt(6, song.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public ArrayList<Song> SearchDatabase(String search) {
        String sql = "SELECT * FROM Songs WHERE Title LIKE ? OR Artist LIKE ?";
        ArrayList<Song> songs = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            String pattern = "%" + search + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String artist = rs.getString("Artist");
                    String title = rs.getString("Title");
                    String genre = rs.getString("Genre");
                    File file = toFile(rs.getString("Filepath"));
                    songs.add(new Song(id, title, artist, genre, file, rs.getInt("Duration")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return songs;
    }

    public void newLink(Playlist playlist, Song song) {
        String sql = "INSERT INTO PlaylistSongs (PlaylistID, SongID) VALUES (?, ?)";

        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, playlist.getId());
            ps.setInt(2, song.getId());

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
        return path == null ? null : new File(path);
    }

}
