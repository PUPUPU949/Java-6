package org.example;

import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

public class Main {
    private static final Scanner scanner = new Scanner(System.in, "UTF-8");
    private static final StudentDAO studentDAO = new StudentDAO();
    private static final CourseDAO courseDAO = new CourseDAO();
    private static final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Меню работы с базой данных ===");
            System.out.println("1. Студенты (StudentDAO)");
            System.out.println("2. Курсы (CourseDAO)");
            System.out.println("3. Записи на курсы (EnrollmentDAO)");
            System.out.println("0. Выход");
            System.out.print("Выберите раздел: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleStudents();
                case "2" -> handleCourses();
                case "3" -> handleEnrollments();
                case "0" -> {
                    System.out.println("Выход из программы.");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Неверный пункт меню.");
            }
        }
    }

    private static void handleStudents() {
        runCrudMenu(
                "Студенты",
                studentDAO,
                () -> {
                    System.out.print("Введите ФИО студента: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Введите группу: ");
                    String group = scanner.nextLine().trim();
                    Student s = new Student(name, group);
                    if (studentDAO.insert(s)) {
                        System.out.println("Студент добавлен: " + s);
                    }
                },
                existing -> {
                    System.out.println("Текущие данные: " + existing);
                    System.out.print("Введите новое ФИО: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Введите новую группу: ");
                    String group = scanner.nextLine().trim();
                    existing.setName(name);
                    existing.setGroupName(group);
                    if (studentDAO.update(existing)) {
                        System.out.println("Данные студента обновлены.");
                    }
                }
        );
    }

    private static void handleCourses() {
        runCrudMenu(
                "Курсы",
                courseDAO,
                () -> {
                    System.out.print("Введите название курса: ");
                    String title = scanner.nextLine().trim();
                    Course c = new Course(title);
                    if (courseDAO.insert(c)) {
                        System.out.println("Курс добавлен: " + c);
                    }
                },
                existing -> {
                    System.out.println("Текущие данные: " + existing);
                    System.out.print("Введите новое название курса: ");
                    String title = scanner.nextLine().trim();
                    existing.setTitle(title);
                    if (courseDAO.update(existing)) {
                        System.out.println("Данные курса обновлены.");
                    }
                }
        );
    }

    private static void handleEnrollments() {
        while (true) {
            System.out.println("\n--- Записи на курсы ---");
            System.out.println("1. Показать все записи (getAll)");
            System.out.println("2. Показать записи подробно (JOIN)");
            System.out.println("3. Найти запись по ID (getById)");
            System.out.println("4. Записать студента на курс (insert)");
            System.out.println("5. Изменить запись (update)");
            System.out.println("6. Удалить запись (delete)");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> printList(enrollmentDAO.getAll());
                case "2" -> printList(enrollmentDAO.getAllDetailed());
                case "3" -> findById(enrollmentDAO);
                case "4" -> {
                    int studentId = readInt("Введите ID студента: ");
                    int courseId = readInt("Введите ID курса: ");
                    Enrollment e = new Enrollment(studentId, courseId);
                    if (enrollmentDAO.insert(e)) {
                        System.out.println("Запись добавлена: " + e);
                    }
                }
                case "5" -> {
                    Enrollment existing = readExistingForUpdate(enrollmentDAO);
                    if (existing != null) {
                        System.out.println("Текущие данные: " + existing);
                        int studentId = readInt("Введите новый ID студента: ");
                        int courseId = readInt("Введите новый ID курса: ");
                        existing.setStudentId(studentId);
                        existing.setCourseId(courseId);
                        if (enrollmentDAO.update(existing)) {
                            System.out.println("Запись обновлена.");
                        }
                    }
                }
                case "6" -> deleteById(enrollmentDAO);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный пункт меню.");
            }
        }
    }

    private static <T> void runCrudMenu(
            String title,
            BaseDAO<T> dao,
            Runnable onInsert,
            Consumer<T> onUpdate
    ) {
        while (true) {
            System.out.println("\n--- " + title + " ---");
            System.out.println("1. Показать все записи (getAll)");
            System.out.println("2. Найти по ID (getById)");
            System.out.println("3. Добавить запись (insert)");
            System.out.println("4. Обновить запись (update)");
            System.out.println("5. Удалить запись (delete)");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> printList(dao.getAll());
                case "2" -> findById(dao);
                case "3" -> onInsert.run();
                case "4" -> {
                    T existing = readExistingForUpdate(dao);
                    if (existing != null) {
                        onUpdate.accept(existing);
                    }
                }
                case "5" -> deleteById(dao);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неверный пункт меню.");
            }
        }
    }

    private static <T> T readExistingForUpdate(BaseDAO<T> dao) {
        int id = readInt("Введите ID для обновления: ");
        T existing = dao.getById(id);
        if (existing == null) {
            System.out.println("Запись с ID " + id + " не найдена.");
        }
        return existing;
    }

    private static <T> void findById(BaseDAO<T> dao) {
        int id = readInt("Введите ID для поиска: ");
        T item = dao.getById(id);
        if (item == null) {
            System.out.println("Запись с ID " + id + " не найдена.");
        } else {
            System.out.println("------------------------------------------------------------");
            System.out.println(item);
            System.out.println("------------------------------------------------------------");
        }
    }

    private static <T> void deleteById(BaseDAO<T> dao) {
        int id = readInt("Введите ID для удаления: ");
        if (dao.delete(id)) {
            System.out.println("Запись с ID " + id + " успешно удалена.");
        } else {
            System.out.println("Запись с ID " + id + " не найдена.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    private static void printList(List<?> list) {
        if (list.isEmpty()) {
            System.out.println("Записи не найдены.");
            return;
        }
        System.out.println("------------------------------------------------------------");
        for (Object item : list) {
            System.out.println(item);
        }
        System.out.println("------------------------------------------------------------");
    }
}
