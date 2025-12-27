package org.example.service;

import org.example.model.*;

import java.util.*;

public class DataManager {
    private List<User> users = new ArrayList<>();
    private List<Artist> artists = new ArrayList<>();
    private List<Album> albums = new ArrayList<>();
    private List<Song> songs = new ArrayList<>();
    private List<Playlist> playlists = new ArrayList<>();

    private final StorageService storageService = new StorageService();
    private static DataManager instance;

    private DataManager() {
        loadData();
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }


    private void loadData() {
        Map<String, Object> data = storageService.loadData();
        this.users = (List<User>) data.getOrDefault("users", new ArrayList<>());
        this.artists = (List<Artist>) data.getOrDefault("artists", new ArrayList<>());
        this.albums = (List<Album>) data.getOrDefault("albums", new ArrayList<>());
        this.songs = (List<Song>) data.getOrDefault("songs", new ArrayList<>());
        this.playlists = (List<Playlist>) data.getOrDefault("playlists", new ArrayList<>());

        rebuildRelationships();
    }

    private void rebuildRelationships() {
        // Очищаем все связи перед восстановлением
        for (Album album : albums) {
            album.getSongs().clear();
        }

        for (Artist artist : artists) {
            artist.getAlbums().clear();
        }

        for (User user : users) {
            user.getPlaylists().clear();
        }

        // Восстанавливаем связи песен с альбомами
        for (Song song : songs) {
            if (song.getAlbum() != null) {
                Album album = findAlbumById(song.getAlbum().getId());
                if (album != null) {
                    song.setAlbum(album);
                    if (!album.getSongs().contains(song)) {
                        album.getSongs().add(song);
                    }
                }
            }
        }

        // Восстанавливаем связи альбомов с исполнителями
        for (Album album : albums) {
            if (album.getArtist() != null) {
                Artist artist = findArtistById(album.getArtist().getId());
                if (artist != null) {
                    album.setArtist(artist);
                    if (!artist.getAlbums().contains(album)) {
                        artist.getAlbums().add(album);
                    }
                }
            }
        }

        // Восстанавливаем связи плейлистов с пользователями
        for (Playlist playlist : playlists) {
            if (playlist.getOwner() != null) {
                User owner = findUserById(playlist.getOwner().getId());
                if (owner != null) {
                    playlist.setOwner(owner);
                    if (!owner.getPlaylists().contains(playlist)) {
                        owner.getPlaylists().add(playlist);
                    }
                }
            }
        }
    }

    private Album findAlbumById(String id) {
        if (id == null) return null;
        for (Album album : albums) {
            if (id.equals(album.getId())) {
                return album;
            }
        }
        return null;
    }

    private Artist findArtistById(String id) {
        if (id == null) return null;
        for (Artist artist : artists) {
            if (id.equals(artist.getId())) {
                return artist;
            }
        }
        return null;
    }

    private Song findSongById(String id) {
        if (id == null) return null;
        for (Song song : songs) {
            if (id.equals(song.getId())) {
                return song;
            }
        }
        return null;
    }

    private User findUserById(String id) {
        if (id == null) return null;
        for (User user : users) {
            if (id.equals(user.getId())) {
                return user;
            }
        }
        return null;
    }

    private Playlist findPlaylistById(String id) {
        if (id == null) return null;
        for (Playlist playlist : playlists) {
            if (id.equals(playlist.getId())) {
                return playlist;
            }
        }
        return null;
    }

    public void saveData() {
        storageService.saveData(artists, albums, songs, playlists, users);
    }

    // === Геттеры ===
    public List<User> getUsers() { return new ArrayList<>(users); }
    public List<Artist> getArtists() { return new ArrayList<>(artists); }
    public List<Album> getAlbums() { return new ArrayList<>(albums); }
    public List<Song> getSongs() { return new ArrayList<>(songs); }
    public List<Playlist> getPlaylists() { return new ArrayList<>(playlists); }

    // === Методы добавления ===
    public void addSong(Song song) {
        if (song == null || findSongById(song.getId()) != null) {
            return;
        }

        if (song.getAlbum() != null) {
            Album album = song.getAlbum();

            if (album.getArtist() != null) {
                Artist artist = album.getArtist();
                Artist existingArtist = findArtistById(artist.getId());

                if (existingArtist == null) {
                    artists.add(artist);
                    existingArtist = artist;
                }

                album.setArtist(existingArtist);

                if (!existingArtist.getAlbums().contains(album)) {
                    existingArtist.addAlbum(album);
                }
            }

            Album existingAlbum = findAlbumById(album.getId());
            if (existingAlbum == null) {
                albums.add(album);
                existingAlbum = album;
            }

            song.setAlbum(existingAlbum);

            if (!existingAlbum.getSongs().contains(song)) {
                existingAlbum.getSongs().add(song);
            }
        }

        songs.add(song);
        saveData();
    }

    public void addAlbum(Album album) {
        if (album == null || findAlbumById(album.getId()) != null) {
            return;
        }

        if (album.getArtist() != null) {
            Artist artist = album.getArtist();
            Artist existingArtist = findArtistById(artist.getId());

            if (existingArtist == null) {
                artists.add(artist);
                existingArtist = artist;
            }

            album.setArtist(existingArtist);

            if (!existingArtist.getAlbums().contains(album)) {
                existingArtist.addAlbum(album);
            }
        }

        for (Song song : album.getSongs()) {
            if (song != null && findSongById(song.getId()) == null) {
                songs.add(song);
                song.setAlbum(album);
            }
        }

        albums.add(album);
        saveData();
    }

    public void addArtist(Artist artist) {
        if (artist == null || findArtistById(artist.getId()) != null) {
            return;
        }
        artists.add(artist);
        saveData();
    }

    public void addPlaylist(Playlist playlist) {
        if (playlist == null || findPlaylistById(playlist.getId()) != null) {
            return;
        }

        if (playlist.getOwner() != null) {
            User owner = playlist.getOwner();
            User existingUser = findUserById(owner.getId());

            if (existingUser == null) {
                users.add(owner);
                existingUser = owner;
            }

            playlist.setOwner(existingUser);

            if (!existingUser.getPlaylists().contains(playlist)) {
                existingUser.getPlaylists().add(playlist);
            }
        }

        playlists.add(playlist);
        saveData();
    }

    // === Методы удаления ===
    public boolean removeSong(Song song) {
        if (song == null) return false;

        // Удаляем из общего списка
        boolean removed = songs.remove(song);

        if (removed) {
            // Удаляем из альбома
            if (song.getAlbum() != null) {
                song.getAlbum().getSongs().remove(song);

                // Проверяем, нужно ли удалить альбом если он пуст
                if (song.getAlbum().getSongs().isEmpty()) {
                    removeAlbum(song.getAlbum());
                }
            }

            // Удаляем из всех плейлистов
            for (Playlist playlist : playlists) {
                playlist.getSongs().remove(song);
            }

            saveData();
            System.out.println("Песня удалена: " + song.getTitle());
        }

        return removed;
    }


    public boolean removePlaylist(Playlist playlist) {
        if (playlist == null) return false;

        // Сохраняем ID перед удалением для поиска
        String playlistId = playlist.getId();

        // Удаляем плейлист из списка
        boolean removed = playlists.removeIf(p -> p.getId().equals(playlistId));

        if (removed) {
            // Находим плейлист, который нужно удалить из пользователя
            Playlist playlistToRemove = null;
            for (Playlist p : playlists) {
                if (p.getId().equals(playlistId)) {
                    playlistToRemove = p;
                    break;
                }
            }

            // Удаляем плейлист из пользователя (владельца)
            if (playlist.getOwner() != null) {
                // Ищем пользователя в списке
                for (User user : users) {
                    if (user.getId().equals(playlist.getOwner().getId())) {
                        // Удаляем плейлист из списка пользователя
                        user.getPlaylists().removeIf(p -> p.getId().equals(playlistId));
                        System.out.println("Плейлист удален из пользователя: " + user.getUsername());
                        break;
                    }
                }
            }

            saveData();
            System.out.println("Плейлист удален: " + playlist.getName());
        }

        return removed;
    }


    public boolean removeAlbum(Album album) {
        if (album == null) return false;

        String albumId = album.getId();
        boolean removed = albums.removeIf(a -> a.getId().equals(albumId));

        if (removed) {
            // Удаляем альбом из исполнителя
            if (album.getArtist() != null) {
                for (Artist artist : artists) {
                    if (artist.getId().equals(album.getArtist().getId())) {
                        artist.getAlbums().removeIf(a -> a.getId().equals(albumId));
                        break;
                    }
                }
            }

            // Удаляем все песни альбома
            List<Song> songsToRemove = new ArrayList<>();
            for (Song song : songs) {
                if (song.getAlbum() != null && song.getAlbum().getId().equals(albumId)) {
                    songsToRemove.add(song);
                }
            }

            for (Song song : songsToRemove) {
                removeSong(song);
            }

            saveData();
        }

        return removed;
    }


    public boolean removeArtist(Artist artist) {
        if (artist == null) return false;

        String artistId = artist.getId();
        boolean removed = artists.removeIf(a -> a.getId().equals(artistId));

        if (removed) {
            // Удаляем все альбомы исполнителя
            List<Album> albumsToRemove = new ArrayList<>();
            for (Album album : albums) {
                if (album.getArtist() != null && album.getArtist().getId().equals(artistId)) {
                    albumsToRemove.add(album);
                }
            }

            for (Album album : albumsToRemove) {
                removeAlbum(album);
            }

            saveData();
        }

        return removed;
    }
}