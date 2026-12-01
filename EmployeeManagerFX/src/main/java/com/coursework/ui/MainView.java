package com.coursework.ui;

import com.coursework.dao.DepartmentDAO;
import com.coursework.dao.EmployeeDAO;
import com.coursework.model.Department;
import com.coursework.model.Employee;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MainView {
    private static final Department ALL_DEPARTMENTS = new Department(0, "Усі підрозділи", "");

    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private final ObservableList<Employee> employeeData = FXCollections.observableArrayList();
    private final ObservableList<Department> departmentData = FXCollections.observableArrayList();

    private TableView<Employee> employeeTable;
    private TableView<Department> departmentTable;

    private TextField positionSearchField;
    private ComboBox<Department> departmentFilterBox;
    private ComboBox<String> sortDateBox;

    public void show(Stage stage) {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab employeesTab = new Tab("Працівники", buildEmployeesPane());
        Tab departmentsTab = new Tab("Підрозділи", buildDepartmentsPane());
        tabPane.getTabs().addAll(employeesTab, departmentsTab);

        loadDepartments();
        loadEmployees();

        stage.setTitle("Облік працівників та підрозділів (Варіант 2)");
        stage.setResizable(true);
        stage.setScene(new Scene(tabPane, 1020, 620));
        stage.setMinWidth(880);
        stage.setMinHeight(520);
        stage.centerOnScreen();
        stage.show();
    }

    // ==================== ВКЛАДКА «ПРАЦІВНИКИ» ====================

    private BorderPane buildEmployeesPane() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(12));

        // Панель пошуку, фільтрації та сортування (до 75 балів)
        positionSearchField = new TextField();
        positionSearchField.setPromptText("Пошук за посадою...");
        positionSearchField.setPrefWidth(200);

        departmentFilterBox = new ComboBox<>();
        departmentFilterBox.setPrefWidth(190);

        sortDateBox = new ComboBox<>(FXCollections.observableArrayList(
                "Без сортування (за ID)",
                "Дата прийняття: спочатку старіші",
                "Дата прийняття: спочатку новіші"
        ));
        sortDateBox.getSelectionModel().selectFirst();
        sortDateBox.setPrefWidth(230);

        Button applyFilterBtn = new Button("Застосувати");
        applyFilterBtn.setOnAction(e -> loadEmployees());

        Button resetFilterBtn = new Button("Скинути");
        resetFilterBtn.setOnAction(e -> {
            positionSearchField.clear();
            departmentFilterBox.getSelectionModel().select(ALL_DEPARTMENTS);
            sortDateBox.getSelectionModel().selectFirst();
            loadEmployees();
        });

        HBox filterBar = new HBox(10,
                new Label("Посада:"), positionSearchField,
                new Label("Підрозділ:"), departmentFilterBox,
                new Label("Сортування:"), sortDateBox,
                applyFilterBtn, resetFilterBtn
        );
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(0, 0, 10, 0));

        // Таблиця працівників
        employeeTable = new TableView<>(employeeData);
        employeeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Employee, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        idCol.setMaxWidth(60);

        TableColumn<Employee, String> nameCol = new TableColumn<>("ПІБ");
        nameCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFullName()));

        TableColumn<Employee, String> posCol = new TableColumn<>("Посада");
        posCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPosition()));

        TableColumn<Employee, BigDecimal> salCol = new TableColumn<>("Зарплата (грн)");
        salCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getSalary()));

        TableColumn<Employee, LocalDate> dateCol = new TableColumn<>("Дата прийняття");
        dateCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getHireDate()));

        TableColumn<Employee, Integer> expCol = new TableColumn<>("Стаж (років)");
        expCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getExperienceYears()));

        TableColumn<Employee, String> deptCol = new TableColumn<>("Підрозділ");
        deptCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDepartmentName()));

        employeeTable.getColumns().addAll(idCol, nameCol, posCol, salCol, dateCol, expCol, deptCol);

        // Панель кнопок CRUD + операції на 85 балів
        Button addBtn = new Button("Додати");
        addBtn.setOnAction(e -> handleAddEmployee());

        Button editBtn = new Button("Редагувати");
        editBtn.setOnAction(e -> handleEditEmployee());

        Button deleteBtn = new Button("Видалити");
        deleteBtn.setOnAction(e -> handleDeleteEmployee());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button raiseSalaryBtn = new Button("Підвищити зарплату за стажем");
        raiseSalaryBtn.setOnAction(e -> handleRaiseSalaryByExperience());

        Button maxExpBtn = new Button("Найбільший стаж у підрозділі");
        maxExpBtn.setOnAction(e -> handleFindMostExperienced());

        HBox bottomBar = new HBox(10, addBtn, editBtn, deleteBtn, spacer, raiseSalaryBtn, maxExpBtn);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        pane.setTop(filterBar);
        pane.setCenter(employeeTable);
        pane.setBottom(bottomBar);
        return pane;
    }

    // ==================== ВКЛАДКА «ПІДРОЗДІЛИ» ====================

    private BorderPane buildDepartmentsPane() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(12));

        departmentTable = new TableView<>(departmentData);
        departmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Department, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        idCol.setMaxWidth(60);

        TableColumn<Department, String> nameCol = new TableColumn<>("Назва підрозділу");
        nameCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getName()));

        TableColumn<Department, String> locCol = new TableColumn<>("Розташування");
        locCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getLocation()));

        departmentTable.getColumns().addAll(idCol, nameCol, locCol);

        Button addBtn = new Button("Додати підрозділ");
        addBtn.setOnAction(e -> handleAddDepartment());

        Button editBtn = new Button("Редагувати");
        editBtn.setOnAction(e -> handleEditDepartment());

        Button deleteBtn = new Button("Видалити");
        deleteBtn.setOnAction(e -> handleDeleteDepartment());

        HBox bottomBar = new HBox(10, addBtn, editBtn, deleteBtn);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        pane.setCenter(departmentTable);
        pane.setBottom(bottomBar);
        return pane;
    }

    // ==================== ЗАВАНТАЖЕННЯ ДАНИХ ====================

    private void loadDepartments() {
        try {
            List<Department> list = departmentDAO.findAll();
            departmentData.setAll(list);

            Department selectedFilter = departmentFilterBox.getValue();
            ObservableList<Department> filterItems = FXCollections.observableArrayList();
            filterItems.add(ALL_DEPARTMENTS);
            filterItems.addAll(list);
            departmentFilterBox.setItems(filterItems);

            if (selectedFilter != null && filterItems.contains(selectedFilter)) {
                departmentFilterBox.setValue(selectedFilter);
            } else {
                departmentFilterBox.setValue(ALL_DEPARTMENTS);
            }
        } catch (SQLException ex) {
            AlertHelper.showSqlError("Не вдалося завантажити підрозділи", ex);
        }
    }

    private void loadEmployees() {
        try {
            String positionQuery = positionSearchField.getText();
            Department selectedDept = departmentFilterBox.getValue();
            Integer deptId = (selectedDept != null && selectedDept.getId() != 0) ? selectedDept.getId() : null;

            String sortOrder = null;
            int sortIndex = sortDateBox.getSelectionModel().getSelectedIndex();
            if (sortIndex == 1) {
                sortOrder = "ASC";
            } else if (sortIndex == 2) {
                sortOrder = "DESC";
            }

            List<Employee> list = employeeDAO.searchAndFilter(positionQuery, deptId, sortOrder);
            employeeData.setAll(list);
        } catch (SQLException ex) {
            AlertHelper.showSqlError("Не вдалося завантажити працівників", ex);
        }
    }

    // ==================== CRUD: ПРАЦІВНИКИ ====================

    private void handleAddEmployee() {
        if (departmentData.isEmpty()) {
            AlertHelper.showWarning("Увага", "Спочатку додайте хоча б один підрозділ.");
            return;
        }
        Optional<Employee> result = showEmployeeDialog(null);
        result.ifPresent(emp -> {
            try {
                employeeDAO.insert(emp);
                loadEmployees();
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка додавання працівника", ex);
            }
        });
    }

    private void handleEditEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Увага", "Виберіть працівника для редагування.");
            return;
        }
        Optional<Employee> result = showEmployeeDialog(selected);
        result.ifPresent(emp -> {
            try {
                employeeDAO.update(emp);
                loadEmployees();
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка оновлення працівника", ex);
            }
        });
    }

    private void handleDeleteEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Увага", "Виберіть працівника для видалення.");
            return;
        }
        if (AlertHelper.showConfirmation("Підтвердження", "Видалити працівника «" + selected.getFullName() + "»?")) {
            try {
                employeeDAO.delete(selected.getId());
                loadEmployees();
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка видалення працівника", ex);
            }
        }
    }

    private Optional<Employee> showEmployeeDialog(Employee existing) {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новий працівник" : "Редагування працівника");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField = new TextField(existing != null ? existing.getFullName() : "");
        TextField posField = new TextField(existing != null ? existing.getPosition() : "");
        TextField salaryField = new TextField(existing != null ? existing.getSalary().toPlainString() : "");
        DatePicker datePicker = new DatePicker(existing != null ? existing.getHireDate() : LocalDate.now());
        ComboBox<Department> deptBox = new ComboBox<>(departmentData);

        if (existing != null) {
            departmentData.stream()
                    .filter(d -> d.getId() == existing.getDepartmentId())
                    .findFirst()
                    .ifPresent(deptBox::setValue);
        } else if (!departmentData.isEmpty()) {
            deptBox.getSelectionModel().selectFirst();
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        grid.add(new Label("ПІБ:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Посада:"), 0, 1);
        grid.add(posField, 1, 1);
        grid.add(new Label("Зарплата (грн):"), 0, 2);
        grid.add(salaryField, 1, 2);
        grid.add(new Label("Дата прийняття:"), 0, 3);
        grid.add(datePicker, 1, 3);
        grid.add(new Label("Підрозділ:"), 0, 4);
        grid.add(deptBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        // Валідація перед закриттям діалогу
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String error = validateEmployeeInput(
                    nameField.getText(), posField.getText(),
                    salaryField.getText(), datePicker.getValue(), deptBox.getValue()
            );
            if (error != null) {
                AlertHelper.showWarning("Некоректні дані", error);
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                BigDecimal salary = new BigDecimal(salaryField.getText().trim().replace(',', '.'));
                Department dept = deptBox.getValue();
                if (existing == null) {
                    return new Employee(nameField.getText().trim(), posField.getText().trim(),
                            salary, datePicker.getValue(), dept.getId());
                } else {
                    return new Employee(existing.getId(), nameField.getText().trim(), posField.getText().trim(),
                            salary, datePicker.getValue(), dept.getId(), dept.getName());
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private String validateEmployeeInput(String name, String position, String salaryText,
                                         LocalDate hireDate, Department dept) {
        if (name == null || name.isBlank()) return "Поле «ПІБ» не може бути порожнім.";
        if (position == null || position.isBlank()) return "Поле «Посада» не може бути порожнім.";
        if (salaryText == null || salaryText.isBlank()) return "Введіть заробітну плату.";
        try {
            BigDecimal salary = new BigDecimal(salaryText.trim().replace(',', '.'));
            if (salary.compareTo(BigDecimal.ZERO) <= 0) {
                return "Заробітна плата повинна бути більшою за 0.";
            }
        } catch (NumberFormatException e) {
            return "Некоректний формат зарплати (введіть число, наприклад 35000.50).";
        }
        if (hireDate == null) return "Виберіть дату прийняття на роботу.";
        if (hireDate.isAfter(LocalDate.now())) return "Дата прийняття не може бути в майбутньому.";
        if (dept == null) return "Виберіть підрозділ.";
        return null;
    }

    // ==================== CRUD: ПІДРОЗДІЛИ ====================

    private void handleAddDepartment() {
        Optional<Department> result = showDepartmentDialog(null);
        result.ifPresent(dept -> {
            try {
                departmentDAO.insert(dept);
                loadDepartments();
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка додавання підрозділу", ex);
            }
        });
    }

    private void handleEditDepartment() {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Увага", "Виберіть підрозділ для редагування.");
            return;
        }
        Optional<Department> result = showDepartmentDialog(selected);
        result.ifPresent(dept -> {
            try {
                departmentDAO.update(dept);
                loadDepartments();
                loadEmployees();
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка оновлення підрозділу", ex);
            }
        });
    }

    private void handleDeleteDepartment() {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Увага", "Виберіть підрозділ для видалення.");
            return;
        }
        if (AlertHelper.showConfirmation("Підтвердження", "Видалити підрозділ «" + selected.getName() + "»?")) {
            try {
                departmentDAO.delete(selected.getId());
                loadDepartments();
                loadEmployees();
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка видалення підрозділу", ex);
            }
        }
    }

    private Optional<Department> showDepartmentDialog(Department existing) {
        Dialog<Department> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новий підрозділ" : "Редагування підрозділу");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        TextField locField = new TextField(existing != null ? existing.getLocation() : "");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        grid.add(new Label("Назва:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Розташування:"), 0, 1);
        grid.add(locField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (nameField.getText().isBlank() || locField.getText().isBlank()) {
                AlertHelper.showWarning("Некоректні дані", "Назва та розташування підрозділу не можуть бути порожніми.");
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                if (existing == null) {
                    return new Department(nameField.getText().trim(), locField.getText().trim());
                } else {
                    return new Department(existing.getId(), nameField.getText().trim(), locField.getText().trim());
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }

    // ==================== ФУНКЦІЇ ВАРІАНТА 2 (НА 85 БАЛІВ) ====================

    private void handleRaiseSalaryByExperience() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Підвищення зарплати за стажем");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField yearsField = new TextField("3");
        TextField percentField = new TextField("10");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        grid.add(new Label("Мінімальний стаж (повних років):"), 0, 0);
        grid.add(yearsField, 1, 0);
        grid.add(new Label("Відсоток підвищення (%):"), 0, 1);
        grid.add(percentField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> response = dialog.showAndWait();
        if (response.isEmpty() || response.get() != ButtonType.OK) {
            return;
        }

        try {
            int minYears = Integer.parseInt(yearsField.getText().trim());
            BigDecimal percent = new BigDecimal(percentField.getText().trim().replace(',', '.'));

            if (minYears < 0) {
                AlertHelper.showWarning("Некоректні дані", "Стаж не може бути від'ємним.");
                return;
            }
            if (percent.compareTo(BigDecimal.ZERO) <= 0 || percent.compareTo(new BigDecimal("500")) > 0) {
                AlertHelper.showWarning("Некоректні дані", "Введіть коректний відсоток підвищення (від 0.01 до 500).");
                return;
            }

            int updatedCount = employeeDAO.increaseSalaryByExperience(minYears, percent);
            loadEmployees();
            AlertHelper.showInfo("Результат операції",
                    String.format("Зарплату підвищено на %s%% для %d працівник(ів) зі стажем від %d р.",
                            percent.toPlainString(), updatedCount, minYears));
        } catch (NumberFormatException ex) {
            AlertHelper.showWarning("Некоректні дані", "Введіть ціле число для стажу та числове значення для відсотка.");
        } catch (SQLException ex) {
            AlertHelper.showSqlError("Помилка підвищення заробітної плати", ex);
        }
    }

    private void handleFindMostExperienced() {
        if (departmentData.isEmpty()) {
            AlertHelper.showWarning("Увага", "Список підрозділів порожній.");
            return;
        }

        ChoiceDialog<Department> dialog = new ChoiceDialog<>(departmentData.get(0), departmentData);
        dialog.setTitle("Найбільший стаж у підрозділі");
        dialog.setHeaderText("Виберіть підрозділ для пошуку");
        dialog.setContentText("Підрозділ:");

        Optional<Department> selected = dialog.showAndWait();
        selected.ifPresent(dept -> {
            try {
                Employee emp = employeeDAO.findMostExperiencedInDepartment(dept.getId());
                if (emp == null) {
                    AlertHelper.showInfo("Результат пошуку",
                            "У підрозділі «" + dept.getName() + "» немає жодного працівника.");
                } else {
                    String info = String.format(
                            "Підрозділ: %s\nПІБ: %s\nПосада: %s\nДата прийняття: %s\nПовний стаж: %d р.\nЗарплата: %s грн",
                            emp.getDepartmentName(), emp.getFullName(), emp.getPosition(),
                            emp.getHireDate(), emp.getExperienceYears(), emp.getSalary().toPlainString()
                    );
                    AlertHelper.showInfo("Працівник із найбільшим стажем", info);
                }
            } catch (SQLException ex) {
                AlertHelper.showSqlError("Помилка пошуку працівника", ex);
            }
        });
    }
}