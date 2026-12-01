-- Таблиця підрозділів
CREATE TABLE departments (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    location VARCHAR(100) NOT NULL
);

-- Таблиця працівників (зв'язок 1:N із підрозділами)
CREATE TABLE employees (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    position VARCHAR(100) NOT NULL,
    salary NUMERIC(10, 2) NOT NULL CHECK (salary > 0),
    hire_date DATE NOT NULL,
    department_id INT NOT NULL REFERENCES departments(id) ON DELETE RESTRICT
);

-- Тестові підрозділи
INSERT INTO departments (name, location) VALUES
    ('Відділ розробки', 'Київ, корпус А'),
    ('Відділ тестування', 'Київ, корпус Б'),
    ('Відділ кадрів', 'Суми, офіс 101'),
    ('Бухгалтерія', 'Суми, офіс 204');

-- Тестові працівники (різний стаж, посади й зарплати для перевірки всіх функцій)
INSERT INTO employees (full_name, position, salary, hire_date, department_id) VALUES
    ('Коваленко Олександр Петрович', 'Senior Java Developer', 58000.00, '2019-03-15', 1),
    ('Мельник Ірина Сергіївна', 'Middle Java Developer', 42000.00, '2022-06-01', 1),
    ('Ткаченко Дмитро Ігорович', 'Junior Java Developer', 26000.00, '2025-02-10', 1),
    ('Бондаренко Анна Олегівна', 'QA Lead', 45000.00, '2020-09-20', 2),
    ('Шевченко Максим Андрійович', 'QA Engineer', 31000.00, '2023-11-05', 2),
    ('Кравченко Наталія Вікторівна', 'HR Manager', 34000.00, '2018-05-12', 3),
    ('Олійник Сергій Васильович', 'Recruiter', 27000.00, '2024-01-18', 3),
    ('Поліщук Олена Миколаївна', 'Головний бухгалтер', 47000.00, '2017-08-01', 4),
    ('Лисенко Артем Юрійович', 'Бухгалтер', 29500.00, '2021-04-14', 4);