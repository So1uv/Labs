package com.taskmanager.repository;

import com.taskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Репозиторій задач — проміжний шар між контролером та моделлю.
 * Зберігає колекцію задач у пам'яті (in-memory).
 */
public class TaskRepository {

    /** Лічильник для генерації унікальних ідентифікаторів */
    private static final AtomicInteger idSequence = new AtomicInteger(3);

    /** In-memory сховище задач */
    private static final List<Task> tasks = new ArrayList<>();

    // Початкові дані з категоріями
    static {
        tasks.add(new Task(1, "Study MVC pattern", "Навчання"));
        tasks.add(new Task(2, "Create JSP interface", "Робота"));
    }

    /**
     * Повертає копію списку всіх задач.
     */
    public static List<Task> findAll() {
        return tasks;
    }

    /**
     * Повертає відфільтрований список задач за категорією (Завдання 6).
     *
     * @param category категорія для фільтрації
     */
    public static List<Task> findByCategory(String category) {
        if (category == null || category.isEmpty() || "Всі".equals(category)) {
            return tasks;
        }
        return tasks.stream()
                .filter(t -> t.getCategory().equals(category))
                .toList();
    }

    /**
     * Збирає статистику: кількість задач у кожній категорії (Завдання 6).
     */
    public static Map<String, Long> getCategoryStats() {
        return tasks.stream()
                .collect(Collectors.groupingBy(Task::getCategory, Collectors.counting()));
    }

    /**
     * Додає нову задачу до колекції.
     */
    public static void add(String title, String category) {
        tasks.add(new Task(idSequence.getAndIncrement(), title, category));
    }

    /**
     * Позначає задачу як виконану за її ідентифікатором.
     */
    public static void markCompleted(int id) {
        tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .ifPresent(t -> t.setCompleted(true));
    }

    /**
     * Видаляє задачу зі списку за її ідентифікатором.
     */
    public static void delete(int id) {
        tasks.removeIf(t -> t.getId() == id);
    }
    
    /**
     * Метод для модульних тестів (очищення стану)
     */
    public static void clear() {
        tasks.clear();
        idSequence.set(1);
    }
}