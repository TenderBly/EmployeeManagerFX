package com.coursework.dao;

import com.coursework.db.DatabaseConnection;
import com.coursework.model.Employee;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> findAll() throws SQLException {
        return searchAndFilter(null, null, null);
    }

    /**
     * Пошук за посадою, фільтрація за підрозділом та сортування за датою прийняття.
     *
     * @param positionQuery фрагмент назви посади (може бути null або порожнім)
     * @param departmentId  ID підрозділу (null — усі підрозділи)
     * @param sortOrder     "ASC" (спочатку старіші), "DESC" (спочатку новіші), або null (за ID)
     */
    public List<Employee> searchAndFilter(String positionQuery, Integer departmentId, String sortOrder) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT e.id, e.full_name, e.position, e.salary, e.hire_date, " +
                "e.department_id, d.name AS department_name " +
                "FROM employees e " +
                "JOIN departments d ON e.department_id = d.id " +
                "WHERE 1 = 1 "
        );

        List<Object> params = new ArrayList<>();

        if (positionQuery != null && !positionQuery.isBlank()) {
            sql.append("AND e.position ILIKE ? ");
            params.add("%" + positionQuery.trim() + "%");
        }

        if (departmentId != null) {
            sql.append("AND e.department_id = ? ");
            params.add(departmentId);
        }

        if ("ASC".equalsIgnoreCase(sortOrder)) {
            sql.append("ORDER BY e.hire_date ASC, e.id ASC");
        } else if ("DESC".equalsIgnoreCase(sortOrder)) {
            sql.append("ORDER BY e.hire_date DESC, e.id ASC");
        } else {
            sql.append("ORDER BY e.id ASC");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRow(rs));
                }
            }
        }
        return employees;
    }

    public void insert(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (full_name, position, salary, hire_date, department_id) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employee.getFullName());
            stmt.setString(2, employee.getPosition());
            stmt.setBigDecimal(3, employee.getSalary());
            stmt.setDate(4, Date.valueOf(employee.getHireDate()));
            stmt.setInt(5, employee.getDepartmentId());
            stmt.executeUpdate();
        }
    }

    public void update(Employee employee) throws SQLException {
        String sql = "UPDATE employees " +
                     "SET full_name = ?, position = ?, salary = ?, hire_date = ?, department_id = ? " +
                     "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employee.getFullName());
            stmt.setString(2, employee.getPosition());
            stmt.setBigDecimal(3, employee.getSalary());
            stmt.setDate(4, Date.valueOf(employee.getHireDate()));
            stmt.setInt(5, employee.getDepartmentId());
            stmt.setInt(6, employee.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Завдання на 85 балів (ч. 1):
     * Підвищує зарплату на заданий відсоток усім працівникам зі стажем >= minYears років.
     *
     * @return кількість оновлених записів у БД
     */
    public int increaseSalaryByExperience(int minYears, BigDecimal percent) throws SQLException {
        String sql = "UPDATE employees " +
                     "SET salary = ROUND(salary * (1 + ? / 100.0), 2) " +
                     "WHERE EXTRACT(YEAR FROM AGE(CURRENT_DATE, hire_date)) >= ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, percent);
            stmt.setInt(2, minYears);
            return stmt.executeUpdate();
        }
    }

    /**
     * Завдання на 85 балів (ч. 2):
     * Повертає працівника з найбільшим стажем (найдавнішою датою прийняття) у вибраному підрозділі.
     */
    public Employee findMostExperiencedInDepartment(int departmentId) throws SQLException {
        String sql = "SELECT e.id, e.full_name, e.position, e.salary, e.hire_date, " +
                     "e.department_id, d.name AS department_name " +
                     "FROM employees e " +
                     "JOIN departments d ON e.department_id = d.id " +
                     "WHERE e.department_id = ? " +
                     "ORDER BY e.hire_date ASC, e.id ASC " +
                     "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, departmentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("position"),
                rs.getBigDecimal("salary"),
                rs.getDate("hire_date").toLocalDate(),
                rs.getInt("department_id"),
                rs.getString("department_name")
        );
    }
}