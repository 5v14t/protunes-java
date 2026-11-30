package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import com._5v14t.protunes.dal.SongDAO;

public class SongManager {
    SongDAO sd = new SongDAO();

    public void createNewSong(Song song) {
        sd.addSong(song);
    }

}
