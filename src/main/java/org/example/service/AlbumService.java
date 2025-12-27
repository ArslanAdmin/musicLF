package org.example.service;

import org.example.model.Album;
import org.example.model.Artist;
import org.example.model.Song;

import java.util.*;
import java.util.stream.Collectors;

public class AlbumService {
    private List<Album> albums;

    public AlbumService(List<Album> albums) {
        this.albums = albums != null ? new ArrayList<>(albums) : new ArrayList<>();
    }

    public List<Album> getAllAlbums() {
        return new ArrayList<>(albums);
    }

    public List<Album> findAlbumsByTitle(String title) {
        return albums.stream()
                .filter(album -> album.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Album> findAlbumsByArtist(Artist artist) {
        return albums.stream()
                .filter(album -> album.getArtist().equals(artist))
                .collect(Collectors.toList());
    }

    public List<Album> findAlbumsByYear(int year) {
        return albums.stream()
                .filter(album -> album.getYear() == year)
                .collect(Collectors.toList());
    }

    public void addAlbum(Album album) {
        albums.add(album);
    }

    public boolean removeAlbum(Album album) {
        return albums.remove(album);
    }

    public Album getAlbumById(String id) {
        return albums.stream()
                .filter(album -> album.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Album> getAlbumsSortedByTitle() {
        return albums.stream()
                .sorted((a1, a2) -> a1.getTitle().compareToIgnoreCase(a2.getTitle()))
                .collect(Collectors.toList());
    }

    public List<Album> getAlbumsSortedByYearDescending() {
        return albums.stream()
                .sorted((a1, a2) -> Integer.compare(a2.getYear(), a1.getYear()))
                .collect(Collectors.toList());
    }

    public int getTotalAlbumCount() {
        return albums.size();
    }
}