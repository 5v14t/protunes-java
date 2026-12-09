package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.PlaylistDAO;
import com._5v14t.protunes.dal.PlaylistSongDAO;

import java.util.List;

public class PlaylistManager {
    private final PlaylistDAO playlistDao = new PlaylistDAO();
    private final PlaylistSongDAO playlistSongDao = new PlaylistSongDAO();

    public void createPlaylist(String name){
        playlistDao.addPlaylist(name);
    }

    public void deletePlaylist(Playlist playlist){
        playlistDao.deletePlaylist(playlist);
    }

    public List<Song> getSongsForPlaylist(Playlist playlist){
        List<Song> songs = playlistSongDao.getSongsForPlaylist(playlist);
        songs.forEach(song -> song.setArtwork(SongMetadataReader.getImage(song)));
        return songs;
    }

    public void renamePlaylist(Playlist playlist, String newName){
        playlistDao.updatePlaylist(playlist, newName);
    }

    public List<Playlist> getPlaylists(){
        return playlistDao.getAllPlaylists();
    }

    public void savePlaylistOrder(Playlist playlist, List<Song> orderedSongs) {
        playlistSongDao.saveOrder(playlist, orderedSongs);
    }

    public void addSongToPlaylist(Playlist playlist, Song song) {
        playlistSongDao.addSongToPlaylist(playlist, song);
    }

    public void removeSongFromPlaylist(Playlist playlist, Song song) {
        playlistSongDao.removeSongFromPlaylist(playlist, song);
    }
}
