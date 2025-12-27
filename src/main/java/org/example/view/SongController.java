package org.example.view;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import java.util.stream.Collectors;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.example.model.Song;
import org.example.model.Genre;
import org.example.service.DataManager;

public class SongController {

    @FXML
    private TableView<Song> songTableView;

    @FXML
    private TableColumn<Song, String> colId;

    @FXML
    private TableColumn<Song, String> colTitle;

    @FXML
    private TableColumn<Song, String> colArtist;

    @FXML
    private TableColumn<Song, String> colAlbum;

    @FXML
    private TableColumn<Song, String> colGenre;

    @FXML
    private TableColumn<Song, String> colDuration;

    @FXML
    private TableColumn<Song, Integer> colRating;

    @FXML
    private TextField txtSearch;

    @FXML
    private ComboBox<Genre> cmbGenreFilter;

    @FXML
    private Button btnAddSong;

    @FXML
    private Button btnEditSong;

    @FXML
    private Button btnDeleteSong;

    @FXML
    private Button btnBack;

    @FXML
    private Label lblStatus;

    private List<Song> allSongs;
    private Stage primaryStage;

    public void initialize() {
        DataManager dataManager = DataManager.getInstance();
        allSongs = dataManager.getSongs();

        setupTableColumns();

        cmbGenreFilter.getItems().setAll(Genre.values());
        cmbGenreFilter.setValue(null);

        btnAddSong.setOnAction(e -> showAddSongDialog());
        btnEditSong.setOnAction(e -> editSelectedSong());
        btnDeleteSong.setOnAction(e -> deleteSelectedSong());
        btnBack.setOnAction(e -> goBackToMain());
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> filterSongs());
        cmbGenreFilter.valueProperty().addListener((observable, oldValue, newValue) -> filterSongs());

        loadAllSongs();
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getId())
        );
        colTitle.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle())
        );
        colArtist.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAlbum().getArtist().getName())
        );
        colAlbum.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAlbum().getTitle())
        );
        colGenre.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getGenre().getDisplayName())
        );
        colDuration.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDurationFormatted())
        );
        colRating.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getRating()).asObject()
        );
    }

    private void loadAllSongs() {
        songTableView.getItems().clear();
        songTableView.getItems().addAll(allSongs);
        lblStatus.setText("Загружено " + allSongs.size() + " песен.");
    }

    private void filterSongs() {
        String searchText = txtSearch.getText().trim().toLowerCase();
        Genre selectedGenre = cmbGenreFilter.getValue();

        List<Song> filteredSongs = allSongs;

        if (!searchText.isEmpty()) {
            filteredSongs = allSongs.stream()
                    .filter(song -> song.getTitle().toLowerCase().contains(searchText))
                    .collect(Collectors.toList());
        }

        if (selectedGenre != null) {
            filteredSongs = allSongs.stream()
                    .filter(song -> song.getGenre() == selectedGenre)
                    .collect(Collectors.toList());
        }

        songTableView.getItems().clear();
        songTableView.getItems().addAll(filteredSongs);
        lblStatus.setText("Найдено " + filteredSongs.size() + " песен.");
    }

    private void showAddSongDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add-song-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Добавить новую песню");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(btnAddSong.getScene().getWindow());
            dialogStage.setScene(scene);

            AddSongController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();
            reloadSongs();

        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка открытия диалога добавления песни.");
        }
    }

    private void editSelectedSong() {
        Song selectedSong = songTableView.getSelectionModel().getSelectedItem();
        if (selectedSong == null) {
            lblStatus.setText("Выберите песню для редактирования.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add-song-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Редактировать песню");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(btnEditSong.getScene().getWindow());
            dialogStage.setScene(scene);

            AddSongController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setEditingSong(selectedSong);

            dialogStage.showAndWait();
            reloadSongs();

        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка открытия диалога редактирования песни.");
        }
    }

    private void deleteSelectedSong() {
        Song selectedSong = songTableView.getSelectionModel().getSelectedItem();
        if (selectedSong == null) {
            lblStatus.setText("Выберите песню для удаления.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить эту песню?");
        alert.setContentText("Песня: " + selectedSong.getTitle() + " (" + selectedSong.getAlbum().getTitle() + ")");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            DataManager dataManager = DataManager.getInstance();

            // Удаляем через DataManager
            boolean removed = dataManager.removeSong(selectedSong);

            if (removed) {
                reloadSongs();
                lblStatus.setText("Песня успешно удалена.");

                // Показываем сообщение об успехе
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Успех");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Песня удалена: " + selectedSong.getTitle());
                successAlert.showAndWait();
            } else {
                lblStatus.setText("Не удалось удалить песню.");

                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Ошибка");
                errorAlert.setHeaderText(null);
                errorAlert.setContentText("Не удалось удалить песню.");
                errorAlert.showAndWait();
            }
        }
    }

    private void reloadSongs() {
        DataManager dataManager = DataManager.getInstance();
        allSongs = dataManager.getSongs();
        loadAllSongs();
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void goBackToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main-view.fxml"));
            Parent root = loader.load();

            MainController controller = loader.getController();
            controller.setPrimaryStage(this.primaryStage);

            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            this.primaryStage.setScene(scene);
            this.primaryStage.setTitle("Система управления медиатекой");
        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка возврата в главное меню.");
        }
    }
}