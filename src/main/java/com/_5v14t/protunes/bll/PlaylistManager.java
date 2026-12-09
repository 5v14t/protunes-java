package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.PlaylistDAO;

import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {
    private final PlaylistDAO pd = new PlaylistDAO();

    public void createPlaylist(String name){
        pd.addNewPlaylist(name);
    }


    public void deletePlaylist(Playlist playlist){
        pd.deletePlaylist(playlist);
    }

    public ArrayList<Song> getSongsOnPlaylist(Playlist playlist){
           return pd.SongsToPlaylist(playlist);
    }

    public void renamePlaylist(Playlist playlist, String newName){
        pd.updatePlaylistDb(playlist, newName);
    }

    public ArrayList<Playlist>  getPlaylists(){
        return pd.getAllPlaylist();
    }

    public void savePlaylistOrder(Playlist playlist, List<Song> orderedSongs) {
        pd.saveOrder(playlist, orderedSongs);
    }
}
