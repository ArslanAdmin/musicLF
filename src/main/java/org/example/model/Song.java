package org.example.model;

import java.io.Serializable;
import java.util.Objects;

public class Song implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id; // уникальный индефикатор
    private String title; // название песни
    private int durationInSeconds; // Длительность в секундах
    private Album album; // ссылка на альбом
    private Genre genre; // жанр
    private int rating; // Рейтинг от 1 до 5

    public Song(String id, String title, int durationInSeconds, Album album, Genre genre, int rating) {
        this.id = id;
        this.title = title;
        this.durationInSeconds = durationInSeconds;
        this.album = album;
        this.genre = genre;
        this.rating = rating;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getDurationInSeconds() { return durationInSeconds; }
    public void setDurationInSeconds(int durationInSeconds) { this.durationInSeconds = durationInSeconds; }

    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }

    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getDurationFormatted() {
        int minutes = durationInSeconds / 60;
        int seconds = durationInSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
    // переопределение
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        return Objects.equals(id, song.id);  // сравнение по ID
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }  // хеш на основании ID

    @Override
    public String toString() {
        return "Song{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", duration=" + getDurationFormatted() +
                ", album=" + (album != null ? album.getTitle() : "null") +
                ", genre=" + (genre != null ? genre : "null") +
                ", rating=" + rating +
                '}';
    }
}