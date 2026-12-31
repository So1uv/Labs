<sup>📒 Readme ver 1.0 04.04.2026 18:12<sup/>

# `Лабораторна робота` `№1` `Основи Java-сервлетів`

[![ReadMe](https://img.shields.io/badge/ReadMe-018EF5?logo=readme&logoColor=fff)](#)
[![](https://img.shields.io/badge/-@Soluvent-%23181717?style=round-square&logo=github)](https://github.com/Soluvent)
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJIDEA-000000.svg?logo=intellij-idea&logoColor=white)
![Java](https://img.shields.io/badge/Java-C38330?style=flat&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white)
![Tomcat](https://img.shields.io/badge/Tomcat-F8DC75?style=flat&logo=apache-tomcat&logoColor=black)
[![Version: 1.0](https://img.shields.io/badge/Version-1.0-blue.svg)](#)

## `📝 Завдання `
### Веб-калькулятор на базі сервлетів (Варіант 6)
  - [x] Створити Maven-проєкт із підтримкою Jakarta Servlet API
  - [x] Реалізувати модель даних Calculation для зберігання параметрів та результату
  - [x] Реалізувати CalculatorServlet для обробки арифметичних операцій
  - [x] Реалізувати підтримку базових операцій (+, -, *, /)
  - [x] Реалізувати обробку POST-запитів для виконання обчислень
  - [x] Додати валідацію введених даних та обробку помилок (ділення на нуль)
  - [x] Налаштувати розгортання застосунку в контейнері Apache Tomcat

## `🧠 Архітектура та логіка роботи `
Застосунок побудований на класичній клієнт-серверній архітектурі. Життєвим циклом сервлетів керує контейнер Apache Tomcat, який відповідає за приймання мережевих з'єднань, маршрутизацію HTTP-запитів та формування відповідей.

```mermaid
graph LR
    A[1. Браузер: Користувач вводить числа] -->|POST запит| B[2. Tomcat: Приймає запит]
    B --> C[3. Сервлет: Витягує числа з запиту]
    C --> D[4. Модель Calculation: Рахує математику]
    D --> E[5. Сервлет: Друкує HTML з результатом]
    E -->|HTML сторінка| F[6. Браузер: Показує результат]
    
    style A fill:#E1F5FE,stroke:#0277BD,stroke-width:2px
    style B fill:#FFF9C4,stroke:#FBC02D,stroke-width:2px
    style C fill:#E8F5E9,stroke:#2E7D32,stroke-width:2px
    style D fill:#F3E5F5,stroke:#6A1B9A,stroke-width:2px
    style E fill:#E8F5E9,stroke:#2E7D32,stroke-width:2px
    style F fill:#E1F5FE,stroke:#0277BD,stroke-width:2px
```
## `🛠️ Детальний розбір реалізації `

### 1. Конфігурація Maven (pom.xml)
> [!NOTE]
> Проєкт використовує `jakarta.servlet-api`. Ця залежність має область видимості (`scope`) `provided`. Це ключовий момент: бібліотека потрібна IDE лише для компіляції коду, а під час реальної роботи застосунку її надає сам сервер (контейнер) Tomcat.

<h4 align="wide">

```xml
<dependencies>
    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>5.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

</h4>

### 2. Модель даних (Calculation.java)
> [!NOTE]
> Згідно з принципами ООП, логіка представлення даних відокремлена від контролера. Клас `Calculation` інкапсулює стан поточної операції (вхідні числа, обрану дію та фінальний результат). Він самостійно відповідає за форматування даних у зручний текстовий вигляд через метод `getFullExpression()`, розвантажуючи таким чином сервлет.

<h4 align="wide">

```java
public class Calculation {
    private double num1;
    private double num2;
    private String operation;
    private double result;

    public Calculation(double n1, double n2, String op, double res) {
        this.num1 = n1;
        this.num2 = n2;
        this.operation = op;
        this.result = res;
    }

    public String getFullExpression() {
        String opSymbol;
        switch (operation) {
            case "add": opSymbol = "+"; break;
            case "subtract": opSymbol = "-"; break;
            case "multiply": opSymbol = "*"; break;
            case "divide": opSymbol = "/"; break;
            default: opSymbol = ""; break;
        }
        return num1 + " " + opSymbol + " " + num2 + " = " + result;
    }
}
```

</h4>

### 3. Сервлет-контролер (CalculatorServlet.java)
> [!NOTE]
> Сервлет реалізує обробку запитів через метод `doPost`, оскільки дані відправляються з HTML-форми і не повинні передаватися у відкритому вигляді через URL (як це робить GET).
> **Особливості:**
> 1. Дані витягуються за допомогою `request.getParameter()`.
> 2. Здійснюється сувора перевірка на ділення на нуль перед виконанням математичних операцій.
> 3. Увесь блок зчитування загорнутий у `try-catch` для захисту від помилок парсингу (`NumberFormatException`), якщо користувач надішле літери замість чисел.

<h4 align="wide">

```java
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
            double result = 0;
            
            // Валідація ділення на нуль
            if (op.equals("divide") && n2 == 0) {
                out.println("<h3>Помилка: Ділення на нуль!</h3>");
                return;
            }
            
            // Арифметична логіка...
            if (op.equals("add")) result = n1 + n2;
            else if (op.equals("subtract")) result = n1 - n2;
            else if (op.equals("multiply")) result = n1 * n2;
            else if (op.equals("divide")) result = n1 / n2;
            
            // Створення об'єкта моделі
            Calculation calc = new Calculation(n1, n2, op, result);
            
            // Генерація відповіді
            out.println("<h1>Результат обчислення</h1>");
            out.println("<p>" + calc.getFullExpression() + "</p>");

        } catch (Exception e) {
            out.println("<h3>Помилка введення даних</h3>");
        }
    }
}
```

</h4>

## `💻 Демонстрація роботи`

### **Сценарії використання**
Застосунок стає доступним за адресою `http://localhost:8080/CalculatorApp` після розгортання в Tomcat.

1. **Стандартне обчислення:** Введення значень `10` та `5` з операцією `+` генерує коректний рядок результату `10.0 + 5.0 = 15.0`.
2. **Обробка виняткових ситуацій (Ділення на нуль):** При спробі виконати ділення на `0`, сервер перериває обчислення і коректно повертає повідомлення `Помилка: Ділення на нуль!`.
3. **Обробка некоректного вводу:** Якщо надіслати порожню форму або текстові символи у поля для чисел, спрацьовує перехоплення винятку і користувач бачить попередження `Помилка введення даних`.

## `📂 Структура проєкту`

```text
CalculatorApp/
├── pom.xml                     <-- Конфігурація збірки Maven та підключені залежності
├── src/
│   └── main/
│       ├── java/com/example/calculator/
│       │   ├── CalculatorServlet.java    <-- Контролер (сервлет, що обробляє HTTP-запити)
│       │   └── model/
│       │       └── Calculation.java      <-- Модель (інкапсулює дані розрахунку)
│       └── webapp/
│           ├── index.jsp                 <-- Клієнтська частина (головна сторінка з формою)
│           └── WEB-INF/
│               └── web.xml               <-- Дескриптор розгортання веб-застосунку
└── target/                               <-- Зкомпільовані класи та архів .war
```
