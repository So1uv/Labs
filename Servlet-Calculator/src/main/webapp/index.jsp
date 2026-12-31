<%@ page contentType="text/html; charset=UTF-8" %>
<html>
<head>
    <title>Web Calculator</title>
</head>
<body>
    <h2>Веб-калькулятор</h2>
    <form action="calculate" method="post">
        <input type="number" name="num1" step="any" required>
        <select name="operation">
            <option value="add">+</option>
            <option value="subtract">-</option>
            <option value="multiply">*</option>
            <option value="divide">/</option>
        </select>
        <input type="number" name="num2" step="any" required>
        <input type="submit" value="Посчитать">
    </form>
</body>
</html>