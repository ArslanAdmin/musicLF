package org.example.view;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.model.Song;
import org.example.model.Album;
import org.example.model.Artist;
import org.example.model.Genre;
import org.example.service.DataManager;

import java.util.Random;

public class AddSongController {

    @FXML
    private TextField txtTitle;

    @FXML
    private TextField txtArtist;

    @FXML
    private TextField txtAlbum;

    @FXML
    private ComboBox<Genre> cmbGenre;

    @FXML
    private TextField txtDuration;

    @FXML
    private Slider sliderRating;

    @FXML
    private Label lblRatingValue;

    @FXML
    private Button btnSave;

    @FXML
    private Button btnCancel;

    private Stage dialogStage;
    private Song editingSong;

    public void initialize() {
        // Заполнение комбобокса жанров
        cmbGenre.getItems().setAll(Genre.values());

        // Настройка слайдера рейтинга
        sliderRating.setMin(1);
        sliderRating.setMax(5);
        sliderRating.setValue(3);
        sliderRating.setShowTickLabels(true);
        sliderRating.setShowTickMarks(true);
        sliderRating.setMajorTickUnit(1);
        sliderRating.setBlockIncrement(1);

        // Обновление метки рейтинга при изменении слайдера
        sliderRating.valueProperty().addListener((observable, oldValue, newValue) -> {
            lblRatingValue.setText(String.valueOf(newValue.intValue()));
        });

        // Настройка кнопок
        btnSave.setOnAction(e -> saveSong());
        btnCancel.setOnAction(e -> dialogStage.close());
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setEditingSong(Song song) {
        this.editingSong = song;
        if (song != null) {
            txtTitle.setText(song.getTitle());
            txtArtist.setText(song.getAlbum().getArtist().getName());
            txtAlbum.setText(song.getAlbum().getTitle());
            cmbGenre.setValue(song.getGenre());
            txtDuration.setText(String.valueOf(song.getDurationInSeconds()));
            sliderRating.setValue(song.getRating());
        }
    }

    private void saveSong() {
        String title = txtTitle.getText().trim();
        String artistName = txtArtist.getText().trim();
        String albumName = txtAlbum.getText().trim();
        Genre genre = cmbGenre.getValue();
        String durationStr = txtDuration.getText().trim();
        int rating = (int) sliderRating.getValue();

        if (title.isEmpty() || artistName.isEmpty() || albumName.isEmpty() || genre == null || durationStr.isEmpty()) {
            showAlert("Ошибка", "Все поля обязательны для заполнения.");
            return;
        }

        int durationInSeconds;
        try {
            durationInSeconds = Integer.parseInt(durationStr);
            if (durationInSeconds <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Длительность должна быть положительным целым числом.");
            return;
        }

        DataManager dataManager = DataManager.getInstance();

        if (editingSong != null) {
            // === РЕЖИМ РЕДАКТИРОВАНИЯ ===
            editingSong.setTitle(title);
            editingSong.setDurationInSeconds(durationInSeconds);
            editingSong.setGenre(genre);
            editingSong.setRating(rating);

            Album currentAlbum = editingSong.getAlbum();
            if (currentAlbum != null) {
                currentAlbum.setTitle(albumName);
                currentAlbum.setYear(2025);

                Artist currentArtist = currentAlbum.getArtist();
                if (currentArtist != null) {
                    currentArtist.setName(artistName);
                    currentArtist.setCountry("Неизвестно");
                }
            }

            dataManager.saveData();

        } else {
            // === РЕЖИМ ДОБАВЛЕНИЯ ===
            // Создаем уникальные ID
            long timestamp = System.currentTimeMillis();
            int random = new Random().nextInt(1000);

            String artistId = "artist_" + timestamp + "_" + random;
            Artist artist = new Artist(artistId, artistName, "Неизвестно");

            String albumId = "album_" + timestamp + "_" + random;
            Album album = new Album(albumId, albumName, 2025, artist);

            String songId = "song_" + timestamp + "_" + random;
            Song song = new Song(songId, title, durationInSeconds, album, genre, rating);

            // ДОБАВЛЯЕМ ТОЛЬКО ПЕСНЮ - DataManager сам свяжет всё!
            dataManager.addSong(song);
        }

        dialogStage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}