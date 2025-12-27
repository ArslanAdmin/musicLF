package org.example.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Modality;
import org.example.model.Playlist;
import org.example.service.DataManager;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class PlaylistController {

    @FXML private TableView<Playlist> playlistTableView;
    @FXML private TableColumn<Playlist, String> colId;
    @FXML private TableColumn<Playlist, String> colName;
    @FXML private TableColumn<Playlist, String> colOwner;
    @FXML private TableColumn<Playlist, Integer> colSongCount;
    @FXML private TableColumn<Playlist, Double> colAvgRating;
    @FXML private TextField txtSearch;
    @FXML private Button btnAddPlaylist;
    @FXML private Button btnEditPlaylist;
    @FXML private Button btnDeletePlaylist;
    @FXML private Button btnBack;
    @FXML private Label lblStatus;

    private Stage primaryStage;
    private List<Playlist> allPlaylists;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    public void initialize() {
        DataManager dataManager = DataManager.getInstance();
        allPlaylists = dataManager.getPlaylists();

        setupTableColumns();
        loadAllPlaylists();

        btnAddPlaylist.setOnAction(e -> showAddPlaylistDialog());
        btnEditPlaylist.setOnAction(e -> editSelectedPlaylist());
        btnDeletePlaylist.setOnAction(e -> deleteSelectedPlaylist());
        btnBack.setOnAction(e -> goBackToMain());
        txtSearch.textProperty().addListener((obs, oldV, newV) -> filterPlaylists());
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getId())
        );
        colName.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName())
        );
        colOwner.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getOwner().getUsername())
        );
        colSongCount.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getSongs().size()).asObject()
        );
        colAvgRating.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getAverageRating()).asObject()
        );
    }

    private void loadAllPlaylists() {
        playlistTableView.getItems().clear();
        playlistTableView.getItems().addAll(allPlaylists);
        lblStatus.setText("Загружено " + allPlaylists.size() + " плейлистов.");
    }

    private void filterPlaylists() {
        String query = txtSearch.getText().trim().toLowerCase();
        var filtered = query.isEmpty()
                ? allPlaylists
                : allPlaylists.stream()
                .filter(p -> p.getName().toLowerCase().contains(query))
                .collect(Collectors.toList());
        playlistTableView.getItems().clear();
        playlistTableView.getItems().addAll(filtered);
        lblStatus.setText("Найдено " + filtered.size() + " плейлистов.");
    }

    private void showAddPlaylistDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add-playlist-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Добавить новый плейлист");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            dialogStage.setScene(scene);

            AddPlaylistController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();
            reloadPlaylists();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть диалог добавления плейлиста.");
        }
    }

    private void editSelectedPlaylist() {
        Playlist selected = playlistTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Выберите плейлист для редактирования.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/add-playlist-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Редактировать плейлист");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            dialogStage.setScene(scene);

            AddPlaylistController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setEditingPlaylist(selected);

            dialogStage.showAndWait();
            reloadPlaylists();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть диалог редактирования.");
        }
    }

    private void deleteSelectedPlaylist() {
        Playlist selected = playlistTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Выберите плейлист для удаления.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить плейлист?");
        alert.setContentText("Плейлист: " + selected.getName() + "\nВладелец: " + selected.getOwner().getUsername());

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                DataManager dataManager = DataManager.getInstance();

                // Удаляем через DataManager
                boolean removed = dataManager.removePlaylist(selected);

                if (removed) {
                    reloadPlaylists();
                    lblStatus.setText("Плейлист успешно удалён.");
                    showAlert(Alert.AlertType.INFORMATION, "Успех", "Плейлист удален: " + selected.getName());
                } else {
                    lblStatus.setText("Не удалось удалить плейлист.");
                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось удалить плейлист.");
                }
            }
        });
    }

    private void reloadPlaylists() {
        DataManager dataManager = DataManager.getInstance();
        allPlaylists = dataManager.getPlaylists();
        loadAllPlaylists();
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
        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка возврата в главное меню.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}