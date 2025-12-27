package org.example.service;

import org.example.model.Artist;

import java.util.*;
import java.util.stream.Collectors;

public class ArtistService {
    private List<Artist> artists;

    public ArtistService(List<Artist> artists) {
        this.artists = artists != null ? new ArrayList<>(artists) : new ArrayList<>();
    }

    public List<Artist> getAllArtists() {
        return new ArrayList<>(artists);
    }

    public List<Artist> findArtistsByName(String name) {
        return artists.stream()
                .filter(artist -> artist.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Artist> findArtistsByCountry(String country) {
        return artists.stream()
                .filter(artist -> artist.getCountry().equalsIgnoreCase(country))
                .collect(Collectors.toList());
    }

    public void addArtist(Artist artist) {
        artists.add(artist);
    }

    public boolean removeArtist(Artist artist) {
        return artists.remove(artist);
    }

    public Artist getArtistById(String id) {
        return artists.stream()
                .filter(artist -> artist.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Artist> getArtistsSortedByName() {
        return artists.stream()
                .sorted((a1, a2) -> a1.getName().compareToIgnoreCase(a2.getName()))
                .collect(Collectors.toList());
    }

    public int getTotalArtistCount() {
        return artists.size();
    }
}