package org.example.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Album implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private int year;
    private Artist artist;
    private List<Song> songs;

    public Album(String id, String title, int year, Artist artist) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.artist = artist;
        this.songs = new ArrayList<>();
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public Artist getArtist() { return artist; }
    public void setArtist(Artist artist) { this.artist = artist; }

    public List<Song> getSongs() {
        if (songs == null) songs = new ArrayList<>(); // ← Защита от null
        return songs;
    }
    public void setSongs(List<Song> songs) { this.songs = songs; }

    // Метод для добавления песни
    public void addSong(Song song) {
        if (song != null && !this.songs.contains(song)) {
            this.songs.add(song);
            // Убедимся, что песня ссылается на этот альбом
            if (song.getAlbum() != this) {
                song.setAlbum(this);
            }
        }
    }

    // equals и hashCode по id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Album album = (Album) o;
        return Objects.equals(id, album.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}