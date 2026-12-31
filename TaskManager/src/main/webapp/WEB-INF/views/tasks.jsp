<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Task Manager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .col-category { font-weight: bold; color: #555; }
        .stats-box { margin-top: 20px; padding: 15px; background: #f8f9fa; border-radius: 8px; border: 1px solid #ddd; }
        .stats-box ul { list-style-type: none; padding: 0; }
        .stats-box li { padding: 5px 0; font-size: 14px; }
        .select-category { padding: 8px; border: 1px solid #ccc; border-radius: 4px; margin-right: 10px; }
    </style>
</head>
<body>

<div class="container">
    <header>
        <h1>📋 Task Manager</h1>
        <p class="subtitle">Система керування завданнями — Категоризація (Варіант 6)</p>
    </header>

    <section class="add-form">
        <h2>Нова задача</h2>
        <form action="${pageContext.request.contextPath}/addTask" method="post">
            <div class="form-row">
                <input type="text" name="title" placeholder="Введіть назву задачі..." required maxlength="200" class="input-text"/>

                <select name="category" class="select-category" required>
                    <option value="" disabled selected>Оберіть категорію...</option>
                    <option value="Робота">Робота</option>
                    <option value="Навчання">Навчання</option>
                    <option value="Особисте">Особисте</option>
                </select>

                <button type="submit" class="btn btn-primary">Додати</button>
            </div>
        </form>
    </section>

    <section class="filters">
        <span class="filter-label">Категорія:</span>
        <a href="${pageContext.request.contextPath}/tasks?category=Всі"
           class="btn btn-filter ${currentCategory == 'Всі' or empty currentCategory ? 'active' : ''}">Всі</a>
        <a href="${pageContext.request.contextPath}/tasks?category=Робота"
           class="btn btn-filter ${currentCategory == 'Робота' ? 'active' : ''}">Робота</a>
        <a href="${pageContext.request.contextPath}/tasks?category=Навчання"
           class="btn btn-filter ${currentCategory == 'Навчання' ? 'active' : ''}">Навчання</a>
        <a href="${pageContext.request.contextPath}/tasks?category=Особисте"
           class="btn btn-filter ${currentCategory == 'Особисте' ? 'active' : ''}">Особисте</a>
    </section>

    <section class="task-list">
        <c:choose>
            <c:when test="${empty tasks}">
                <div class="empty-state">
                    <p>Задач у цій категорії не знайдено.</p>
                </div>
            </c:when>
            <c:otherwise>
                <table class="task-table">
                    <thead>
                    <tr>
                        <th>#</th>
                        <th>Назва</th>
                        <th>Категорія</th>
                        <th>Статус</th>
                        <th>Дії</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="task" items="${tasks}">
                        <tr class="${task.completed ? 'row-completed' : ''}">
                            <td class="col-id">${task.id}</td>
                            <td class="col-title"><c:out value="${task.title}"/></td>
                            <td class="col-category">
                                <span class="badge" style="background:#e2e3e5; color:#383d41;"><c:out value="${task.category}"/></span>
                            </td>
                            <td class="col-status">
                                <c:choose>
                                    <c:when test="${task.completed}">
                                        <span class="badge badge-done">✓ Виконано</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-active">● Активна</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="col-actions">
                                <c:if test="${!task.completed}">
                                    <a href="${pageContext.request.contextPath}/completeTask?id=${task.id}"
                                       class="btn btn-success btn-sm" title="Позначити як виконане">Виконати</a>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/deleteTask?id=${task.id}"
                                   class="btn btn-danger btn-sm" title="Видалити задачу"
                                   onclick="return confirm('Видалити задачу «<c:out value="${task.title}"/>»?')">Видалити</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>

                <div class="task-count">Показано задач: <strong>${fn:length(tasks)}</strong></div>
            </c:otherwise>
        </c:choose>

        <div class="stats-box">
            <h3>📊 Статистика по категоріях</h3>
            <ul>
                <c:choose>
                    <c:when test="${empty categoryStats}">
                        <li>Немає даних для статистики</li>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="entry" items="${categoryStats}">
                            <li><strong><c:out value="${entry.key}"/>:</strong> ${entry.value} задач(і)</li>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </section>
</div>

</body>
</html>