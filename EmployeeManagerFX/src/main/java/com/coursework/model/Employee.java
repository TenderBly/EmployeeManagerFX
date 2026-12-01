package com.coursework.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

public class Employee {
    private int id;
    private String fullName;
    private String position;
    private BigDecimal salary;
    private LocalDate hireDate;
    private int departmentId;
    private String departmentName;

    public Employee(int id, String fullName, String position, BigDecimal salary,
                    LocalDate hireDate, int departmentId, String departmentName) {
        this.id = id;
        this.fullName = fullName;
        this.position = position;
        this.salary = salary;
        this.hireDate = hireDate;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
    }

    public Employee(String fullName, String position, BigDecimal salary,
                    LocalDate hireDate, int departmentId) {
        this(0, fullName, position, salary, hireDate, departmentId, "");
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    /**
     * Повертає кількість повних років стажу на поточну дату.
     */
    public int getExperienceYears() {
        if (hireDate == null || hireDate.isAfter(LocalDate.now())) {
            return 0;
        }
        return Period.between(hireDate, LocalDate.now()).getYears();
    }
}