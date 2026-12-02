package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Playlist;
import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.SongDAO;

import java.util.ArrayList;

public class SongManager {
    SongDAO sd = new SongDAO();

    public void createNewSong(Song song) {
        sd.addSong(song);
    }

    public ArrayList<Song> getAllSongs(){
       return sd.getAllSongs();
    }

    public void addSongtoPlaylist(Playlist playlist, Song song){
        sd.newLink(playlist, song);
    }

    public void removeSongfromPlaylist(Playlist playlist, Song song){sd.removeLink(playlist, song);}

    public void deleteSong(Song song){sd.deleteSong(song);}

    public void editSong(Song song, String title, String artist, String genre){sd.updateDatabaseSong(song, title, artist, genre);}
}
