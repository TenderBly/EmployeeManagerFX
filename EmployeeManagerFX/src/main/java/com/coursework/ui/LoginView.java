package com.coursework.ui;

import com.coursework.db.DatabaseConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LoginView {

    public void show(Stage stage) {
        Label titleLabel = new Label("Підключення до PostgreSQL");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        TextField hostField = new TextField("localhost");
        TextField portField = new TextField("5432");
        TextField dbField = new TextField("employee_manager_db");
        TextField userField = new TextField("postgres");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Введіть пароль");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        grid.add(new Label("Хост:"), 0, 0);
        grid.add(hostField, 1, 0);
        grid.add(new Label("Порт:"), 0, 1);
        grid.add(portField, 1, 1);
        grid.add(new Label("База даних:"), 0, 2);
        grid.add(dbField, 1, 2);
        grid.add(new Label("Логін:"), 0, 3);
        grid.add(userField, 1, 3);
        grid.add(new Label("Пароль:"), 0, 4);
        grid.add(passField, 1, 4);

        Button connectButton = new Button("Підключитися");
        connectButton.setDefaultButton(true);
        connectButton.setPrefWidth(160);

        connectButton.setOnAction(e -> {
            String host = hostField.getText().trim();
            String port = portField.getText().trim();
            String dbName = dbField.getText().trim();
            String user = userField.getText().trim();
            String pass = passField.getText();

            if (host.isEmpty() || port.isEmpty() || dbName.isEmpty() || user.isEmpty()) {
                AlertHelper.showWarning("Помилка вводу", "Заповніть усі обов'язкові поля підключення.");
                return;
            }

            DatabaseConnection.configure(host, port, dbName, user, pass);
            try {
                DatabaseConnection.testConnection();
                new MainView().show(stage);
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Не вдалося підключитися до БД", ex);
            }
        });

        VBox root = new VBox(15, titleLabel, grid, connectButton);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Авторизація — Облік працівників");
        stage.setScene(new Scene(root, 380, 320));
        stage.setResizable(false);
        stage.show();
    }
}