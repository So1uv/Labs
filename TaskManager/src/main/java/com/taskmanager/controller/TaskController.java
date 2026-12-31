package com.taskmanager.controller;

import com.taskmanager.repository.TaskRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/tasks")
public class TaskController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String category = req.getParameter("category");
        req.setAttribute("tasks", TaskRepository.findByCategory(category));
        req.setAttribute("categoryStats", TaskRepository.getCategoryStats());
        req.setAttribute("currentCategory", category);
        req.getRequestDispatcher("/WEB-INF/views/tasks.jsp").forward(req, resp);
    }
}