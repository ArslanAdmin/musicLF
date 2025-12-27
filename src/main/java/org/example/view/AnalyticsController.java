package org.example.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import org.example.model.Song;
import org.example.service.AnalyticsService;
import org.example.service.DataManager;

public class AnalyticsController {

    @FXML
    private TextArea txtReport;

    @FXML
    private Button btnRunClustering;

    @FXML
    private Button btnBack;

    @FXML
    private Label lblStatus;

    private Stage primaryStage;

    @FXML
    public void initialize() {
        txtReport.setEditable(false);
        txtReport.setWrapText(true);

        btnRunClustering.setOnAction(e -> runClustering());
        btnBack.setOnAction(e -> goBackToMain());

        lblStatus.setText("Готово. Нажмите 'Запустить кластеризацию' для анализа.");
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void runClustering() {
        try {
            // Загрузка данных через DataManager
            DataManager dataManager = DataManager.getInstance();
            var songs = dataManager.getSongs();

            if (songs == null || songs.isEmpty()) {
                txtReport.setText("Нет данных для анализа. Добавьте песни в медиатеку.");
                lblStatus.setText("Анализ невозможен: медиатека пуста.");
                return;
            }

            // Выполнение кластеризации
            AnalyticsService analyticsService = new AnalyticsService();
            int k = Math.min(3, songs.size()); // Не более 3 кластеров, если мало данных
            var clusters = analyticsService.performKMeansClustering(songs, k);

            // Отображение отчёта
            String report = analyticsService.getClusteringReport(clusters);
            txtReport.setText(report);
            lblStatus.setText("Кластеризация успешно выполнена.");

        } catch (Exception ex) {
            ex.printStackTrace();
            String errorMsg = "Ошибка при выполнении анализа: " + ex.getMessage();
            txtReport.setText(errorMsg);
            lblStatus.setText("Ошибка анализа.");
        }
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
            if (lblStatus != null) {
                lblStatus.setText("Ошибка возврата в главное меню.");
            }
        }
    }
}