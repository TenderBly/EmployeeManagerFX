package com.coursework.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.sql.SQLException;
import java.util.Optional;

public class AlertHelper {

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showSqlError(String context, SQLException ex) {
        String sqlState = ex.getSQLState();
        String message;

        if ("23503".equals(sqlState)) {
            message = "Неможливо видалити запис, оскільки на нього посилаються інші дані (наприклад, у підрозділі є працівники).";
        } else if ("23505".equals(sqlState)) {
            message = "Запис із такими унікальними даними вже існує в базі даних.";
        } else if ("28P01".equals(sqlState)) {
            message = "Невірний логін або пароль для підключення до PostgreSQL.";
        } else if ("3D000".equals(sqlState)) {
            message = "Вказану базу даних не знайдено на сервері PostgreSQL.";
        } else {
            message = context + ":\n" + ex.getMessage();
        }

        showError("Помилка бази даних", message);
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}