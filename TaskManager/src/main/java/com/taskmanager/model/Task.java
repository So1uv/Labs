package com.taskmanager.model;

/**
 * Модель предметної області — сутність "Завдання".
 * Інкапсулює атрибути задачі: ідентифікатор, назву, категорію та ознаку виконання.
 */
public class Task {

    private int id;
    private String title;
    private String category; // Завдання 6: Категорія задачі
    private boolean completed;

    public Task(int id, String title, String category) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.completed = false;
    }

    // --- Getters ---
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
    
    public String getCategory() {
        return category;
    }

    public boolean isCompleted() {
        return completed;
    }

    // --- Setters ---
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', category='" + category + "', completed=" + completed + "}";
    }
}