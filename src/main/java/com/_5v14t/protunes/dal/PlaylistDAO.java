package com._5v14t.protunes.dal;

import com._5v14t.protunes.be.Playlist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO {
    private final ConnectionManager connectionManager = new ConnectionManager();


    public void addPlaylist(String name) {
        String sql = "INSERT INTO Playlists (name) VALUES (?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public List<Playlist> getAllPlaylists() {
        String sql = "SELECT * FROM Playlists";
        ArrayList<Playlist> playlists = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                playlists.add(new Playlist(name, id));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return playlists;
    }

    public void updatePlaylist(Playlist playlist, String newName) {
        String sql = "UPDATE Playlists SET Name = ? WHERE Id = ?";

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setInt(2, playlist.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void deletePlaylist(Playlist playlist) {
        String deleteLinks = "DELETE FROM PlaylistSongs WHERE PlaylistID = ?";
        String deletePlaylist  = "DELETE FROM Playlists WHERE Id = ?";

        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);              // both deletes succeed or neither does
            try (PreparedStatement ps1 = conn.prepareStatement(deleteLinks);
                 PreparedStatement ps2 = conn.prepareStatement(deletePlaylist)) {

                ps1.setInt(1, playlist.getId());
                ps1.executeUpdate();

                ps2.setInt(1, playlist.getId());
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
}

