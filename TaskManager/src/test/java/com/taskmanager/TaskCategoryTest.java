package com.taskmanager;

import com.taskmanager.model.Task;
import com.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TaskCategoryTest {

    @BeforeEach
    void setUp() {
        // Очищаємо базу перед кожним тестом, щоб вони були незалежними
        TaskRepository.clear();
    }

    @Test
    void testCategoryIsSetOnCreation() {
        // Тест 1: перевіряє коректність встановлення категорії при створенні задачі
        TaskRepository.add("Test Task", "Робота");
        Task task = TaskRepository.findAll().get(0);
        
        assertEquals("Робота", task.getCategory(), "Категорія має встановлюватись коректно при створенні задачі");
    }

    @Test
    void testFilterByCategory() {
        // Тест 2: перевіряє фільтрацію задач за категорією
        TaskRepository.add("Task 1", "Робота");
        TaskRepository.add("Task 2", "Навчання");
        TaskRepository.add("Task 3", "Робота");
        TaskRepository.add("Task 4", "Особисте");

        List<Task> workTasks = TaskRepository.findByCategory("Робота");
        
        assertEquals(2, workTasks.size(), "Має знайти рівно 2 задачі категорії 'Робота'");
        assertTrue(workTasks.stream().allMatch(t -> t.getCategory().equals("Робота")), "Всі відфільтровані задачі повинні мати категорію 'Робота'");
    }

    @Test
    void testCategoryStatsCalculation() {
        // Тест 3: перевіряє правильність обчислення кількості задач у кожній категорії
        TaskRepository.add("Task 1", "Робота");
        TaskRepository.add("Task 2", "Навчання");
        TaskRepository.add("Task 3", "Робота");
        TaskRepository.add("Task 4", "Навчання");
        TaskRepository.add("Task 5", "Робота");

        Map<String, Long> stats = TaskRepository.getCategoryStats();

        assertEquals(3L, stats.get("Робота"), "Кількість задач 'Робота' має бути 3");
        assertEquals(2L, stats.get("Навчання"), "Кількість задач 'Навчання' має бути 2");
        assertNull(stats.get("Особисте"), "Категорії 'Особисте' не повинно бути в статистиці, оскільки задач немає");
    }
}