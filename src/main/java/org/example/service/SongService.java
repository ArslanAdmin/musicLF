package org.example.service;

import org.example.model.Song;
import org.example.model.Album;
import org.example.model.Genre;

import java.util.*;
import java.util.stream.Collectors;

public class SongService {
    private List<Song> songs;

    public SongService(List<Song> songs) {
        this.songs = songs != null ? new ArrayList<>(songs) : new ArrayList<>();
    }

    public List<Song> getAllSongs() {
        return new ArrayList<>(songs);
    }

    public List<Song> findSongsByTitle(String title) {
        return songs.stream()
                .filter(song -> song.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Song> findSongsByArtist(String artistName) {
        return songs.stream()
                .filter(song -> song.getAlbum().getArtist().getName().toLowerCase().contains(artistName.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Song> findSongsByGenre(Genre genre) {
        return songs.stream()
                .filter(song -> song.getGenre() == genre)
                .collect(Collectors.toList());
    }

    public List<Song> findSongsByRating(int minRating) {
        return songs.stream()
                .filter(song -> song.getRating() >= minRating)
                .collect(Collectors.toList());
    }

    public List<Song> findSongsByDurationRange(int minSeconds, int maxSeconds) {
        return songs.stream()
                .filter(song -> song.getDurationInSeconds() >= minSeconds && song.getDurationInSeconds() <= maxSeconds)
                .collect(Collectors.toList());
    }

    public void addSong(Song song) {
        songs.add(song);
    }

    public boolean removeSong(Song song) {
        return songs.remove(song);
    }

    public Song getSongById(String id) {
        return songs.stream()
                .filter(song -> song.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Song> getSongsSortedByTitle() {
        return songs.stream()
                .sorted((s1, s2) -> s1.getTitle().compareToIgnoreCase(s2.getTitle()))
                .collect(Collectors.toList());
    }

    public List<Song> getSongsSortedByRatingDescending() {
        return songs.stream()
                .sorted((s1, s2) -> Integer.compare(s2.getRating(), s1.getRating()))
                .collect(Collectors.toList());
    }

    public List<Song> getSongsSortedByDurationAscending() {
        return songs.stream()
                .sorted((s1, s2) -> Integer.compare(s1.getDurationInSeconds(), s2.getDurationInSeconds()))
                .collect(Collectors.toList());
    }

    public double getAverageRating() {
        if (songs.isEmpty()) return 0.0;
        return songs.stream().mapToInt(Song::getRating).average().orElse(0.0);
    }

    public int getTotalSongCount() {
        return songs.size();
    }
}