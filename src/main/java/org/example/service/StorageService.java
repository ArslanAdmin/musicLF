package org.example.service;

import org.example.model.*;

import java.io.*;
import java.util.*;

public class StorageService {
    private static final String DATA_FILE = "media_library.dat";


    public void saveData(
            List<Artist> artists,
            List<Album> albums,
            List<Song> songs,
            List<Playlist> playlists,
            List<User> users
    ) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(artists);
            oos.writeObject(albums);
            oos.writeObject(songs);
            oos.writeObject(playlists);
            oos.writeObject(users);
            System.out.println("✓ Данные успешно сохранены в " + DATA_FILE);
        } catch (IOException e) {
            System.err.println("✗ Ошибка сохранения: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @SuppressWarnings("unchecked")
    public Map<String, Object> loadData() {
        Map<String, Object> data = new HashMap<>();
        File dataFile = new File(DATA_FILE);

        if (!dataFile.exists()) {
            System.out.println("ℹ️ Файл данных не найден. Создаём новый.");
            return createEmptyDataMap();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            data.put("artists", (List<Artist>) ois.readObject());
            data.put("albums", (List<Album>) ois.readObject());
            data.put("songs", (List<Song>) ois.readObject());
            data.put("playlists", (List<Playlist>) ois.readObject());
            data.put("users", (List<User>) ois.readObject());
            System.out.println("✓ Данные успешно загружены из " + DATA_FILE);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("✗ Ошибка загрузки: " + e.getMessage());
            e.printStackTrace();
            // Возвращаем пустые списки при ошибке
            return createEmptyDataMap();
        }

        return data;
    }

    private Map<String, Object> createEmptyDataMap() {
        Map<String, Object> empty = new HashMap<>();
        empty.put("artists", new ArrayList<Artist>());
        empty.put("albums", new ArrayList<Album>());
        empty.put("songs", new ArrayList<Song>());
        empty.put("playlists", new ArrayList<Playlist>());
        empty.put("users", new ArrayList<User>());
        return empty;
    }
}