package com._5v14t.protunes.be;

public class Playlist {
    private String playlistName;
    private int id;

// constructor
    public Playlist(String name, int id) {
        this.playlistName = name;
        this.id = id;
    }

// Getters
    public String getName() {return playlistName;}
    public int getId() {return id;}

    @Override
    public String toString() {
        return getName(); // or return name;
    }

}
