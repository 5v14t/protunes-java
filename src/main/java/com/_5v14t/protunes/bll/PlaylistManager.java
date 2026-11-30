package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.dal.PlaylistDAO;

import java.util.ArrayList;

public class PlaylistManager {
    private final PlaylistDAO pd = new PlaylistDAO();

    public void createPlaylist(String name){
        pd.addNewPlaylist(name);
        pd.getPlaylistByName(name);
    }

    public void deletePlaylist(String name){

    }

    public ArrayList<Playlist>  getPlaylists(){
        return pd.getAllPlaylist();
    }

}
