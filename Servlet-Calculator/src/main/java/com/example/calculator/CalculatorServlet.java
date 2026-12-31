package com.example.calculator;

import com.example.calculator.model.Calculation;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/calculate")
public class CalculatorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            double n1 = Double.parseDouble(request.getParameter("num1"));
            double n2 = Double.parseDouble(request.getParameter("num2"));
            String op = request.getParameter("operation");
            double res = 0;

            if (op.equals("add")) res = n1 + n2;
            else if (op.equals("subtract")) res = n1 - n2;
            else if (op.equals("multiply")) res = n1 * n2;
            else if (op.equals("divide")) {
                if (n2 != 0) res = n1 / n2;
                else {
                    out.println("<h3>Ошибка: Деление на ноль!</h3>");
                    return;
                }
            }

            Calculation calc = new Calculation(n1, n2, op, res);

            out.println("<html><body>");
            out.println("<h1>Результат вычисления</h1>");
            out.println("<p>" + calc.getFullExpression() + "</p>");
            out.println("<a href='index.jsp'>Назад</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            out.println("<h3>Ошибка ввода данных</h3>");
        }
    }
}