package org.example.view;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.model.Playlist;
import org.example.model.User;
import org.example.service.DataManager;

import java.time.Instant;
import java.util.Random;

public class AddPlaylistController {

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtOwner;

    private Stage dialogStage;
    private Playlist editingPlaylist;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setEditingPlaylist(Playlist playlist) {
        this.editingPlaylist = playlist;
        if (playlist != null) {
            txtName.setText(playlist.getName());
            txtOwner.setText(playlist.getOwner().getUsername());
        }
    }

    @FXML
    private void initialize() {
        // Инициализация не требуется
    }

    @FXML
    private void savePlaylist() {
        String name = txtName.getText().trim();
        String ownerName = txtOwner.getText().trim();

        if (name.isEmpty() || ownerName.isEmpty()) {
            ViewUtils.showAlert(Alert.AlertType.ERROR, "Ошибка", "Все поля обязательны.");
            return;
        }

        // Получаем единый источник данных
        DataManager dataManager = DataManager.getInstance();

        if (editingPlaylist != null) {
            // === РЕЖИМ РЕДАКТИРОВАНИЯ ===
            editingPlaylist.setName(name);
            // Обновляем владельца
            User owner = editingPlaylist.getOwner();
            if (owner != null) {
                owner.setUsername(ownerName);
                owner.setEmail(ownerName.toLowerCase() + "@example.com");
            }
            dataManager.saveData(); // Сохраняем всё

        } else {
            // === РЕЖИМ ДОБАВЛЕНИЯ ===
            String userId = generateId();
            User owner = new User(userId, ownerName, ownerName.toLowerCase() + "@example.com");

            String playlistId = generateId();
            Playlist playlist = new Playlist(playlistId, name, owner);

            // Добавляем через DataManager
            dataManager.addPlaylist(playlist);
        }

        dialogStage.close();
    }

    @FXML
    private void cancel() {
        dialogStage.close();
    }

    private String generateId() {
        return "pl_" + Instant.now().toEpochMilli() + "_" + new Random().nextInt(1000);
    }
}