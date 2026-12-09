package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.PlaylistDAO;
import com._5v14t.protunes.dal.PlaylistSongDAO;

import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {
    private final PlaylistDAO pd = new PlaylistDAO();
    private final PlaylistSongDAO playlistSongDao = new PlaylistSongDAO();

    public void createPlaylist(String name){
        pd.addNewPlaylist(name);
    }

    public void deletePlaylist(Playlist playlist){
        pd.deletePlaylist(playlist);
    }

    public List<Song> getSongsOnPlaylist(Playlist playlist){
        List<Song> songs = playlistSongDao.getSongsForPlaylist(playlist);
        songs.forEach(song -> song.setArtwork(SongMetadataReader.getImage(song)));
        return songs;
    }

    public void renamePlaylist(Playlist playlist, String newName){
        pd.updatePlaylistDb(playlist, newName);
    }

    public ArrayList<Playlist>  getPlaylists(){
        return pd.getAllPlaylist();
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
