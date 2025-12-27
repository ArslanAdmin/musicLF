package org.example.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private VBox mainMenuVBox;

    @FXML
    private Button btnManageSongs;

    @FXML
    private Button btnManagePlaylists;

    @FXML
    private Button btnAnalytics;

    @FXML
    private Button btnExit;

    @FXML
    private Label lblStatus;

    private Stage primaryStage;

    public void initialize() {
        // Настройка действий для кнопок
        btnManageSongs.setOnAction(e -> showSongManagementView());
        btnManagePlaylists.setOnAction(e -> showPlaylistManagementView());
        btnAnalytics.setOnAction(e -> showAnalyticsView());
        btnExit.setOnAction(e -> System.exit(0));

        lblStatus.setText("Готово. Выберите действие из меню.");
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }


    private void showSongManagementView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/song-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            Stage stage = (Stage) btnManageSongs.getScene().getWindow(); // ← получаем текущий Stage

            SongController controller = loader.getController();
            controller.setPrimaryStage(stage); // ← передаём его контроллеру!

            stage.setScene(scene);
            stage.setTitle("Управление песнями");
        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка загрузки окна управления песнями.");
        }
    }

    private void showPlaylistManagementView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/playlist-view.fxml"));
            Parent root = loader.load();


            PlaylistController controller = loader.getController();
            controller.setPrimaryStage(this.primaryStage);

            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setTitle("Управление плейлистами");
        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка загрузки окна управления плейлистами.");
        }
    }

    private void showAnalyticsView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/analytics-view.fxml"));
            Parent root = loader.load();

            AnalyticsController controller = loader.getController();
            controller.setPrimaryStage(this.primaryStage); // ← ЭТО ОБЯЗАТЕЛЬНО!

            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

            primaryStage.setScene(scene);
            primaryStage.setTitle("Аналитика медиатеки");
        } catch (IOException e) {
            e.printStackTrace();
            lblStatus.setText("Ошибка загрузки окна аналитики.");
        }
    }
}